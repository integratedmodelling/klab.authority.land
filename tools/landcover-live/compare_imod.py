"""Run identical established-worldview requests on the baseline and modified Reasoners."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import tempfile

from run import host_classpath, launch


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ("worldview", "capture", "odo", "baseline-api", "baseline-reasoner"):
        parser.add_argument("--" + name, type=Path, required=True)
    parser.add_argument("--services", type=Path, default=Path("../klab-services"))
    parser.add_argument("--classpath", type=Path, default=Path("target/land-server-classpath.txt"))
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[2]
    os.chdir(root)
    output = Path(tempfile.mkdtemp(prefix="imod-", dir=root / "target"))
    print("Compatibility output", output, flush=True)
    inputs = [Path(shutil.copyfile(p, output / name)) for p, name in
              ((args.worldview, "worldview.json"), (args.capture, "catalog.json"), (args.odo, "odo.owl"))]
    before = output / "baseline"
    after = output / "modified"
    before.mkdir()
    after.mkdir()
    classpaths = {after: host_classpath(args.services, args.classpath, after),
                  before: host_classpath(args.services, args.classpath, before,
                                         {"klab.core.api": args.baseline_api,
                                          "klab.services.reasoner": args.baseline_reasoner})}
    source = root / "tools/landcover-live"
    launch("javac", ["-encoding", "UTF-8", "-proc:none", "-cp", classpaths[after], "-d", output,
                     source / "LandCoverLive.java", source / "PublishedEditFixture.java", source / "ImodAuthoritiesLive.java"], output)
    for folder in (before, after):
        print("Testing", folder.name, flush=True)
        launch("java", ["-Xmx3g", "-Dklab.data.directory=" + (folder / "data").as_posix(),
                        "-cp", str(output) + os.pathsep + classpaths[folder],
                        "org.integratedmodelling.klab.services.reasoner.internal.ImodAuthoritiesLive",
                        *inputs, folder], folder)
    baseline = json.loads((before / "imod.json").read_bytes())
    modified = json.loads((after / "imod.json").read_bytes())
    if baseline != modified:
        raise ValueError("Authority results differ. Compare " + str(before / "imod.json") + " and " + str(after / "imod.json"))
    hashes = {folder.name: {jar.name: hashlib.sha256(jar.read_bytes()).hexdigest()
                            for jar in folder.glob("*.jar")} for folder in (before, after)}
    (output / "comparison.json").write_text(json.dumps({"identical": True, "hostJars": hashes,
                                                        "result": modified}, indent=2), encoding="utf-8")
    print("Identical authority results", output / "comparison.json", flush=True)


if __name__ == "__main__":
    main()
