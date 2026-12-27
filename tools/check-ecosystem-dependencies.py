"""Summarize public ECOSYSTEM comparisons. Run after EcosystemMediationAudit."""
import argparse
import csv
import json
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SHARED = "ecosystem_dependencies_v1"
GET = "get21_ecosystem_pilot"


def rows(path):
    with path.open(encoding="utf-8-sig", newline="") as stream:
        return list(csv.DictReader(stream, delimiter="\t"))


def table(path, header, records):
    with path.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(header)
        writer.writerows(records)


def summarize(directory):
    claims = defaultdict(set)
    ancestors = defaultdict(set)
    support = defaultdict(Counter)
    for row in rows(directory / "matches.tsv"):
        catalog, code, target = row["catalog"], row["code"], row["dependency"]
        if catalog == SHARED:
            if target != code:
                ancestors[code].add(target)
        else:
            if target in claims[catalog, code]:
                raise ValueError(f"Duplicate match for {catalog}/{code} and {target}")
            claims[catalog, code].add(target)
            support[target][catalog] += 1

    def most_specific(names):
        broader = set().union(*(ancestors[name] for name in names))
        return " ".join(sorted(names - broader))

    catalogs = sorted({catalog for catalog, _ in claims})
    inventories = {p.stem for p in (ROOT / "src/main/resources/ecosystems").glob("*.tsv")
                   if p.stem not in ("dependencies", "findings")}
    if {name.split("_")[0] for name in catalogs} != inventories:
        raise ValueError("Missing or stale ecosystem inventories")
    dependencies = rows(ROOT / "src/main/resources/ecosystems/dependencies.tsv")
    if set(support) != {row["alias"] for row in dependencies}:
        raise ValueError("Missing or stale dependency coverage")
    for catalog in catalogs:
        name = catalog.split("_")[0]
        inventory = rows(ROOT / f"src/main/resources/ecosystems/{name}.tsv")
        if {r["code"] for r in inventory} != {c for k, c in claims if k == catalog}:
            raise ValueError(f"Missing or stale native coverage for {catalog}")

    table(directory / "support.tsv", ["dependency", "catalogs", *catalogs],
          ([name, len(counts), *(counts[c] for c in catalogs)]
           for name, counts in sorted(support.items())))
    table(directory / "specific.tsv", ["catalog", "code", "mostSpecificDependencies"],
          ([catalog, code, most_specific(names)] for (catalog, code), names in sorted(claims.items())))

    cases = json.loads((ROOT / "docs/data/ecosystem-comparison-cases.json").read_text(encoding="utf-8"))
    pairs = []
    for case in cases["cases"]:
        if case["runtimeAssertion"] or case["officialCrosswalk"]:
            raise ValueError("Review cases must remain hypotheses")
        left = case["getCode"]
        for right in case["eunisCodes"]:
            native = case["eunisCatalog"]
            a, b = claims[GET, left], claims[native, right]
            if not a or not b:
                raise ValueError(f"Uncovered case {case['id']}")
            pairs.append([case["id"], left, native, right, most_specific(a & b),
                          most_specific(a - b), most_specific(b - a), case["requiredEvidence"]])
    table(directory / "cases.tsv", ["case", "get", "catalog", "eunis", "mostSpecificCommon",
          "getEvidenceOnly", "eunisEvidenceOnly", "stillToReview"], pairs)

    for catalog in catalogs:
        hits = [v for (k, _), v in claims.items() if k == catalog]
        print(catalog, len(hits), "sources,", len(set.union(*hits)), "dependencies,", sum(map(len, hits)), "matches")
    print(len(support), "dependencies,", sum(len(s) > 1 for s in support.values()),
          "with multiple catalogs,", len(pairs), "review pairs")


def render(directory):
    """Build a local, self-contained view of the measured relations."""
    import base64
    import hashlib
    import re

    resources = ROOT / "src/main/resources"
    vocabulary = resources / "ecosystems"
    listings = {
        GET: ("GET 2.1", "ecosystems.get", "get21"),
        "eunis2021_terrestrial_pilot": ("EUNIS terrestrial", "ecosystems.eunis_terrestrial", "eunis2021-terrestrial"),
        "eunis2022_marine_pilot": ("EUNIS marine", "ecosystems.eunis_marine", "eunis2022-marine"),
        "eunis2012_inland_pilot": ("EUNIS inland", "ecosystems.eunis_inland", "eunis2012-inland"),
    }
    sources, cases, overlaps = {}, [], []
    findings = {r["name"]: r for r in rows(vocabulary / "findings.tsv")}

    def footprint(facts):
        result = set()
        pending = list(facts)
        while pending:
            key = pending.pop()
            if key not in result:
                result.add(key)
                pending.extend(findings.get(key, {}).get("entails", "").split())
        return result

    def display(key):
        if key.startswith("!"):
            return "excludes " + display(key[1:])
        if "|" in key:
            return "(" + " or ".join(map(display, key.split("|"))) + ")"
        return findings[key]["reference"]

    for catalog, (_, namespace, ref) in listings.items():
        inventory = json.loads((resources / "reference" / (ref + "-level3.json")).read_text(encoding="utf-8"))
        labels = {row["code"]: row["label"] for row in inventory["entries"] + inventory.get("selectedDeeperRecords", [])}
        cumulative = {}
        for r in rows(vocabulary / (catalog.split("_")[0] + ".tsv")):
            code = r["code"]
            facts = footprint(r["facts"].split()) | cumulative.get(r["parent"], set())
            cumulative[code] = facts
            sources[catalog + "/" + code] = dict(catalog=catalog, code=code, level=r["level"],
                label=r["label"] or labels[code], note=r["note"], facts=" · ".join(sorted(map(display, facts))),
                hits={}, namespace=namespace)
    for r in rows(directory / "matches.tsv"):
        if r["catalog"] == SHARED:
            continue
        item = sources[r["catalog"] + "/" + r["code"]]
        item["hits"][r["dependency"]] = int(r["distance"])
        item["alias"] = item["namespace"] + ":" + r["alias"]
    for r in rows(directory / "specific.tsv"):
        sources[r["catalog"] + "/" + r["code"]]["specific"] = r["mostSpecificDependencies"].split()
    for r in rows(directory / "containments.tsv"):
        overlaps.append([r["catalog"] + "/" + r[k] for k in ("broaderEvidence", "narrowerEvidence")])
    for r in rows(directory / "cases.tsv"):
        cases.append([GET + "/" + r["get"], r["catalog"] + "/" + r["eunis"], r["case"], r["stillToReview"]])
    deps = {r["alias"]: dict(label=r["label"], note=r["note"], parents=r["parents"].split())
            for r in rows(vocabulary / "dependencies.tsv")}
    data = dict(deps=deps, sources=sources, cases=cases, overlaps=overlaps,
                editions={k: v[0] for k, v in listings.items()})
    page = (ROOT / "tools/ecosystem-review.html").read_text(encoding="utf-8")
    for tag in ("script", "style"):
        text = re.search(f"<{tag}>(.*?)</{tag}>", page, re.S).group(1)
        digest = base64.b64encode(hashlib.sha256(text.encode()).digest()).decode()
        page = page.replace(f"@{tag.upper()}_HASH@", digest)
    encoded = json.dumps(data, ensure_ascii=False, separators=(",", ":")).replace("<", "\\u003c")
    (directory / "ecosystem-review.html").write_bytes(page.replace("@JSON@", encoded).encode())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, nargs="?", default=ROOT / "target/ecosystem-mediation")
    args = parser.parse_args()
    summarize(args.directory)
    render(args.directory)
