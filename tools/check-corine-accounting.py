"""Check the real CORINE annotation against a five-catalog LAND audit.

Requires Python 3, javaproperties, JDK 21 and the installed k.LAB read_worldview
client. Contact only the authenticated Resources owner and the public WCS. No
service credentials, downloaded legend or rasters are written to the report.
"""
import argparse
import base64
import csv
from datetime import datetime, timezone
import hashlib
import importlib.util
import json
from pathlib import Path
import re
import subprocess
import tempfile
from urllib.parse import quote, urlencode
from urllib.request import build_opener

WCS = "https://integratedmodelling.org/geoserver/im-data-global-landcover/wcs"
OWNER = "im.resources-main"
ROOT = "land:LandCover"
# Same Lyon footprint as the project testcase. The 2006 coverage uses the
# enclosing EPSG:3035 box of the four transformed corners, on its own 100 m grid.
CLIP = ["Lat(45.72,45.78)", "Long(4.78,4.86)"]
LAEA = ["X(3914424,3921085)", "Y(2525748,2532830)"]

COUNTER = """import javax.imageio.ImageIO;
import java.nio.file.Path;
import java.util.TreeMap;
class CountGrid {
  public static void main(String[] args) throws Exception {
    for (String file : args) {
      var raster = ImageIO.read(Path.of(file).toFile()).getRaster();
      if (raster.getNumBands() != 1) throw new IllegalStateException("Expected one band");
      var counts = new TreeMap<Integer, Integer>();
      for (int y = 0; y < raster.getHeight(); y++)
        for (int x = 0; x < raster.getWidth(); x++)
          counts.merge(raster.getSample(x, y, 0), 1, Integer::sum);
      counts.forEach((key, count) -> System.out.println(file + " " + key + " " + count));
    }
  }
}
"""


def require(ok, message):
    if not ok:
        raise ValueError(message)


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def read_sources(args):
    source = args.project / "src/data/land/eu/corine.kim"
    text = source.read_text(encoding="utf-8-sig")
    match = re.search(r"\bmodel\s+([^;]+?)\s+as\s+type\s+of\s+land:LandCover\s+named\s+"
                      r"corine_accounting\s+classified\s+according\s+to\s+([^\s;]+)\s*;", text)
    require(match, "Missing corine_accounting model or classification")
    layers = [s.strip() for s in match[1].split(",")]
    legend = match[2]
    require(len(layers) == 4 and all(s.startswith(OWNER + ":") for s in [*layers, legend]),
            "Expected four accounting layers and their Resources owner's legend")
    summary = json.loads((args.audit / "summary.json").read_bytes())
    require(summary["passesStrictGate"] and summary["sha256"]["codelists.json"] == sha(args.codelists),
            "Run LandPilotAudit with this repository document first")
    with (args.audit / "coverage.tsv").open(encoding="utf-8", newline="") as stream:
        requests = {r["candidate"][4:]: r["requests"].split()
                    for r in csv.DictReader(stream, delimiter="\t") if r["candidate"].startswith("CLC-")}
    published = json.loads(args.codelists.read_bytes())["codelists"]["land.corine.rules"]
    identities = {}
    for alias, encoded in published["entries"].items():
        prefix, payload = encoded.split(":", 1)
        catalog, _, _, code = json.loads(base64.urlsafe_b64decode(payload + "=" * (-len(payload) % 4)))
        require(prefix == "entry1" and catalog == published["listId"], alias)
        identities["land.corine.rules:" + alias] = code
    require(len(identities) == len(requests) == 44 and set(identities.values()) == set(requests)
            and all(requests.values()), "Incomplete 44-class CORINE coverage")
    return source, layers, legend, identities, requests


def run(args):
    source, layers, legend, identities, requests = read_sources(args)
    spec = importlib.util.spec_from_file_location("read_worldview", args.reader)
    service = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(service)
    token, services = service.authenticate(Path.home() / ".klab/klab.cert")
    hosts = [s["urls"][0] for s in services if s["identityType"] == "RESOURCES" and s["id"] == OWNER]
    require(len(hosts) == 1, "Missing or ambiguous Resources owner")

    def mapping(revision=None):
        body = {"invocation": legend, "role": "CODES", "expectedRevision": revision}
        result = json.loads(service.request(hosts[0], "/readMapping", token=token, payload=body))
        require(result["invocation"] == legend and result["role"] == "CODES", legend)
        return result

    table = mapping()
    require(table["root"] == ROOT and [x["name"] for x in table["columns"]][:2] == ["code", "concept"],
            "Unexpected legend schema")
    codes = {}
    for row in table["rows"]:
        key, value = row[0]["value"], row[1]["value"]
        require(key not in codes and not any(c["wildcard"] for c in row), key)
        codes[key] = identities[value]
    require(len(codes) == 88 and all(codes.get(key) == key for key in requests), "Bad official codes")
    # This edition numbers its grid keys in ascending official code order.
    for index, code in enumerate(sorted(requests, key=int), 1):
        require(codes.get(str(index)) == code, f"Grid code {index} must identify CORINE {code}")
    report = dict(sourceSha256=sha(source), codelistsSha256=sha(args.codelists), legend=legend,
                  revision=table["revision"], keys=len(codes), classes=len(requests),
                  sharedMatches=sum(map(len, requests.values())), layers={})
    with tempfile.TemporaryDirectory() as temp:
        dest = Path(temp)
        for year, urn in zip((2000, 2006, 2012, 2018), layers):
            res = json.loads(service.request(hosts[0], "/api/v1/retrieve/RESOURCE/" + quote(urn, safe=":"),
                                             token=token))
            require(res["urn"] == urn and res["adapterType"] == "wcs" and f"clc{year}" in urn, urn)
            clock = next(d["parameters"]["delegate"] for d in res["geometry"]["dimensions"]
                         if d["type"] == "TIME")
            dates = [datetime.fromtimestamp(clock[k] / 1000, timezone.utc).date().isoformat()
                     for k in ("tstart", "tend")]
            require(dates[0] <= f"{year}-01-01" < dates[1], f"{year} outside resource interval")
            params = res["parameters"]["delegate"]
            require(params["serviceUrl"] == WCS and params["wcsVersion"] == "2.0.1", "Unexpected WCS")
            box = LAEA if year == 2006 else CLIP
            query = urlencode(dict(service="WCS", request="GetCoverage", version="2.0.1",
                                   coverageId=params["wcsIdentifier"], format="image/tiff", subset=box), doseq=True)
            with build_opener(service.NoRedirect).open(WCS + "?" + query, timeout=60) as response:
                raw = response.read(2_000_000)
            require(len(raw) < 2_000_000 and raw[:2] in (b"II", b"MM"), "Expected a small TIFF")
            (dest / f"{year}.tif").write_bytes(raw)
            report["layers"][str(year)] = dict(urn=urn, interval=dates, classes={}, pixels=0)
        (dest / "CountGrid.java").write_text(COUNTER, encoding="utf-8")
        output = subprocess.check_output(["java", "CountGrid.java", *sorted(p.name for p in dest.glob("*.tif"))],
                                         cwd=dest, text=True)
        for line in output.splitlines():
            file, raw_code, count = line.split()
            layer = report["layers"][file[:4]]
            require(raw_code in codes, f"Unmapped pixel {raw_code} in {file}")
            code = codes[raw_code]
            layer["classes"][raw_code] = dict(pixels=int(count), source=code, matches=requests[code])
            layer["pixels"] += int(count)
        require(all(layer["pixels"] for layer in report["layers"].values()), "Empty sample")
    fresh = mapping(table["revision"])
    require(fresh["revision"] == table["revision"] and not fresh["rows"], "Mapping changed during test")
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("project", type=Path)
    cli.add_argument("codelists", type=Path)
    cli.add_argument("--audit", type=Path, default=Path("target/land-pilot/classpath"))
    cli.add_argument("--reader", type=Path, default=Path.home() / ".agents/skills/klab-worldview-elicitation/scripts/read_worldview.py")
    run(cli.parse_args())
