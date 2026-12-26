"""Rebuild the read-only LAND reference for LandAudit.vue (Python 3.10+, standard library)."""

import argparse
import base64
import csv
import hashlib
import json
import re
from collections import Counter
from pathlib import Path


OUTPUT = Path(__file__).resolve().parents[1] / "src/main/webui/land-audit-reference.json"
# The NLCD validation record pins the Stage 6 record, which in turn pins Stage 5.
VALIDATION = "83b99b98970ba67ede3b4e4e40e69d3e83ddc551b8c0efb2f308f84e3ac00450"
CATALOGS = {
    "CLC": ("land.corine.rules", "CORINE Land Cover 2018"),
    "IGBP": ("land.modis.rules", "MODIS IGBP 6.1"),
    "WC": ("land.worldcover.rules", "ESA WorldCover 2021"),
    "DEP": ("land.dependencies", "LAND shared cover dependencies"),
}

# Captured codelists preserve aliases and stable IDs, but omit the display labels.
# These names were copied from the verified Stage 6 resources (inputs.resourceHashes).
# Do not read current provider resources when regenerating historical observations.
LABELS = {
    "CLC-111": "Continuous urban fabric",
    "CLC-112": "Discontinuous urban fabric",
    "CLC-121": "Industrial or commercial units and public facilities",
    "CLC-122": "Road and rail networks and associated land",
    "CLC-123": "Port areas",
    "CLC-124": "Airports",
    "CLC-131": "Mineral extraction sites",
    "CLC-132": "Dump sites",
    "CLC-133": "Construction sites",
    "CLC-141": "Green urban areas",
    "CLC-142": "Sport and leisure facilities",
    "CLC-211": "Non-irrigated arable land",
    "CLC-212": "Permanently irrigated arable land",
    "CLC-213": "Rice fields",
    "CLC-221": "Vineyards",
    "CLC-222": "Fruit tree and berry plantations",
    "CLC-223": "Olive groves",
    "CLC-231": "Pastures, meadows and other permanent grasslands under agricultural use",
    "CLC-241": "Annual crops associated with permanent crops",
    "CLC-242": "Complex cultivation patterns",
    "CLC-243": "Land principally occupied by agriculture, with significant areas of natural vegetation",
    "CLC-244": "Agro-forestry areas",
    "CLC-311": "Broad-leaved forest",
    "CLC-312": "Coniferous forest",
    "CLC-313": "Mixed forest",
    "CLC-321": "Natural grassland",
    "CLC-322": "Moors and heathland",
    "CLC-323": "Sclerophyllous vegetation",
    "CLC-324": "Transitional woodland/shrub",
    "CLC-331": "Beaches, dunes, and sand plains",
    "CLC-332": "Bare rock",
    "CLC-333": "Sparsely vegetated areas",
    "CLC-334": "Burnt areas",
    "CLC-335": "Glaciers and perpetual snow",
    "CLC-411": "Inland marshes",
    "CLC-412": "Peatbogs",
    "CLC-421": "Coastal salt marshes",
    "CLC-422": "Salines",
    "CLC-423": "Intertidal flats",
    "CLC-511": "Water courses",
    "CLC-512": "Water bodies",
    "CLC-521": "Coastal lagoons",
    "CLC-522": "Estuaries",
    "CLC-523": "Sea and ocean",
    "IGBP-1": "Evergreen needleleaf forests",
    "IGBP-2": "Evergreen broadleaf forests",
    "IGBP-3": "Deciduous needleleaf forests",
    "IGBP-4": "Deciduous broadleaf forests",
    "IGBP-5": "Mixed forests",
    "IGBP-6": "Closed shrublands",
    "IGBP-7": "Open shrublands",
    "IGBP-8": "Woody savannas",
    "IGBP-9": "Savannas",
    "IGBP-10": "Grasslands",
    "IGBP-11": "Permanent wetlands",
    "IGBP-12": "Croplands",
    "IGBP-13": "Urban and built-up lands",
    "IGBP-14": "Cropland/natural vegetation mosaics",
    "IGBP-15": "Permanent snow and ice",
    "IGBP-16": "Barren",
    "IGBP-17": "Water bodies",
    "WC-10": "Tree cover",
    "WC-20": "Shrubland",
    "WC-30": "Grassland",
    "WC-40": "Cropland",
    "WC-50": "Built-up",
    "WC-60": "Bare / sparse vegetation",
    "WC-70": "Snow and ice",
    "WC-80": "Permanent water bodies",
    "WC-90": "Herbaceous wetland",
    "WC-95": "Mangroves",
    "WC-100": "Moss and lichen"
}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def verified(path, digest):
    # The original manifest contains both Windows and Unix byte hashes. Reconstruct
    # either checkout convention, but never accept changes to the text itself.
    raw = path.read_bytes().replace(b"\r\n", b"\n")
    require(any(hashlib.sha256(text).hexdigest() == digest
                for text in (raw, raw.replace(b"\n", b"\r\n"))), f"Digest mismatch: {path}")
    return raw.decode("utf-8-sig")


def catalog(tag, published, requests):
    namespace, title = CATALOGS[tag]
    source = published[namespace]
    aliases = {}
    versions = set()
    for alias, identity in source["entries"].items():
        require(identity.startswith("entry1:"), identity)
        provider, version, edition, code = json.loads(base64.urlsafe_b64decode(identity[7:] + "==="))
        require(provider == source["listId"] and code not in aliases, identity)
        aliases[code] = alias
        versions.add((version, edition))
    (version, edition), = versions
    entries = []
    if tag == "DEP":
        for row in requests:
            key = row["alias"]
            label = re.sub(r"([a-z])([A-Z0-9])", r"\1 \2", key)
            entries.append(dict(code=key, label=label, alias=aliases[key],
                                parents=row["parents"].split(), meaning=row["meaning"]))
    else:
        for code in sorted(aliases, key=int):
            entries.append(dict(code=code, label=LABELS[tag + "-" + code], alias=aliases[code], parents=[]))
    require(len(entries) == len(aliases), tag)
    return dict(id=source["listId"], title=title, edition=edition, version=version, entries=entries)


def holdout(receipt, source):
    # Restricted to the three adjacent header fields of the pinned first draft.
    rows = re.findall(r'^  - code: "(\d+)"\n    alias: (\w+)\n    label: "([^"\n]+)"$', source, re.M)
    entries = [dict(code=code, label=label, alias=alias, parents=[])
               for code, alias, label in sorted(rows, key=lambda row: int(row[0]))]
    require(len(entries) == len({row["code"] for row in entries}) == 20, "Incorrect NLCD entries")
    return dict(id=receipt["source"], title="US NLCD · legacy legend", edition=receipt["sourceVersion"],
                version=receipt["edition"], entries=entries)


def add_matrix(cells, content, source_prefix="", target_prefix=""):
    rows = csv.reader(content.splitlines(), delimiter="\t")
    _, *targets = next(rows)
    for source, *values in rows:
        for target, token in zip(targets, values, strict=True):
            pair = source_prefix + source, target_prefix + target
            require(pair not in cells and re.fullmatch(r"[0-9]+|[DX?]", token), f"Invalid cell {pair}")
            cells[pair] = token


def build(imod):
    evidence = imod / "review/evidence/ontology--land"
    native = evidence / "mediation-20261226"
    nlcd = evidence / "nlcd-20261226"
    receipt = json.loads(verified(nlcd / "validation.json", VALIDATION))
    stage6 = json.loads(verified(native / "stage6.json", receipt["stage6RecordSHA256"]))
    stage5 = json.loads(verified(native / "stage5.json", stage6["previousEvidenceSHA256"]))

    def shared(name):
        return verified(native / name, stage6["files"][name])

    def first(name):
        return verified(nlcd / name, receipt["evidenceSHA256"][name])

    published = json.loads(shared("stage6-codelists.json"))["codelists"]
    requests = list(csv.DictReader(shared("stage6-requests.tsv").splitlines(), delimiter="\t"))
    catalogs = {key: catalog(key, published, requests) for key in CATALOGS}
    catalogs["NLCD"] = holdout(receipt, first("first.yaml"))
    keys = {key: [key + "-" + e["code"] for e in cat["entries"]] for key, cat in catalogs.items()}
    for item in catalogs["DEP"]["entries"]:
        require(["DEP-" + k for k in item["parents"]] == stage6["hierarchy"]["parents"]["DEP-" + item["code"]],
                f"Incorrect parents: {item['code']}")

    # Stage 6 stores its native block as the Stage 5 observations plus one observed
    # change. Replay the recorded change only, without invoking today's matcher.
    cells = {}
    add_matrix(cells, verified(native / "stage5-distances.tsv", stage5["files"]["stage5-distances.tsv"]))
    for direction, (before, after) in stage6["nativeRules"]["changes"].items():
        pair = tuple(direction.split("->"))
        require(cells[pair] == "?" and before == ["UNKNOWN", "-1", "UNKNOWN", "false"]
                and after == ["INCOMPATIBLE", "-1", "UNKNOWN", "true"], f"Unexpected delta: {direction}")
        cells[pair] = "X"
    require(Counter(cells.values())["?"] == 60 and len(cells) == 72 * 72, "Incomplete native matrix")
    add_matrix(cells, shared("stage6-coverage.tsv"), "", "DEP-")
    add_matrix(cells, shared("stage6-reverse.tsv"), "DEP-")
    add_matrix(cells, shared("stage6-hierarchy.tsv"), "DEP-", "DEP-")
    add_matrix(cells, first("coverage.tsv"), "NLCD-", "DEP-")
    add_matrix(cells, first("reverse.tsv"), "DEP-", "NLCD-")
    add_matrix(cells, first("within.tsv"), "NLCD-", "NLCD-")

    # Every holdout cell must also agree with the separate actor run. Distances
    # alone cannot tell an UNKNOWN from an INCOMPATIBLE result.
    actor = list(csv.DictReader(first("actor.tsv").splitlines(), delimiter="\t"))
    require(len(actor) == 2320, "Incomplete actor audit")
    for row in actor:
        token = cells[row["candidate"], row["target"]]
        status = "COMPATIBLE" if token.isdigit() else "UNKNOWN" if token == "?" else "INCOMPATIBLE"
        require((status, token if token.isdigit() else "-1") == (row["status"], row["distance"]),
                f"Actor disagrees: {row['candidate']} to {row['target']}")

    matrices = {}
    for a, source in catalogs.items():
        targets = matrices[source["id"]] = {}
        for b, target in catalogs.items():
            # No NLCD-to-other-native experiment was made in either direction.
            if "NLCD" in (a, b) and {a, b} - {"NLCD", "DEP"}:
                continue
            targets[target["id"]] = [
                " ".join(cells.pop((x, y)) for y in keys[b]) for x in keys[a]
            ]
    require(not cells, "Unassigned comparison results")
    return dict(title="Stage 6 + NLCD · " + receipt["date"], revision=VALIDATION,
                # The historical audit supplied binding bytes, not a live preview policy ID.
                policyFingerprint="reference:" + receipt["bindingSHA256"],
                domain=stage6["domain"], mode=stage6["mode"], worldview="imod",
                coverageComparison=stage6["coverageComparison"], catalogs=list(catalogs.values()),
                matrices=matrices, stage6RecordSHA256=receipt["stage6RecordSHA256"])


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("imod", type=Path, help="Local imod project root with frozen review evidence")
    parser.add_argument("--check", action="store_true", help="Compare the existing asset without rewriting it")
    args = parser.parse_args()
    text = json.dumps(build(args.imod), ensure_ascii=False, separators=(",", ":")) + "\n"
    if args.check:
        require(OUTPUT.read_text(encoding="utf-8") == text, f"Regenerate {OUTPUT}")
    else:
        OUTPUT.write_bytes(text.encode("utf-8"))
    print(f"{OUTPUT.name}: SHA-256 {hashlib.sha256(text.encode()).hexdigest()} (LF)")
