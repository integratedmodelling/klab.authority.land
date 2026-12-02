"""Run the LAND component against the locally built Reasoner on a private loopback port."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
from zipfile import ZipFile


MODULES = ("klab.core.api", "klab.core.common", "klab.core.services",
           "klab.services.resources", "klab.services.reasoner", "klab.services.reasoner.server")


def host_classpath(services, dependencies, output, replacements=None):
    jars = []
    for module in MODULES:
        name = module + "-1.0.0-SNAPSHOT.jar"
        source = (replacements or {}).get(module, services / module / "target" / name)
        if not source.is_file():
            raise FileNotFoundError("Build the services module containing " + str(source))
        jars.append(Path(shutil.copyfile(source, output / name)).as_posix())
    return os.pathsep.join([*jars, dependencies.read_text().strip().replace("\\", "/")])


def launch(binary, options, output):
    argument_file = output / (binary + ".args")
    argument_file.write_text("\n".join('"' + str(opt).replace("\\", "/").replace('"', '\\"') + '"'
                                       for opt in options), encoding="utf-8")
    subprocess.run([binary, "@" + str(argument_file)], check=True)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--services", type=Path, default=Path("../klab-services"))
    parser.add_argument("--classpath", type=Path, default=Path("target/land-server-classpath.txt"))
    parser.add_argument("--jar", type=Path, default=Path("target/klab.authority.land-component-1.0.0-SNAPSHOT.jar"))
    parser.add_argument("--browser", action="store_true", help="Exercise Crosswalking in headless Edge using the dashboard's Playwright dependencies")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[2]
    os.chdir(root)
    (root / "target").mkdir(exist_ok=True)
    output = Path(tempfile.mkdtemp(prefix="lc-", dir=root / "target"))
    print("Live test output", output, flush=True)
    cp = host_classpath(args.services, args.classpath, output)
    component = Path(shutil.copyfile(args.jar, output / args.jar.name))
    with ZipFile(component) as archive:
        source = Path("src/main/resources")
        for file in [source / "vocabularies/landcover.kwv", *source.glob("catalogs/*_rules_v1.yaml")]:
            if archive.read(file.relative_to(source).as_posix()) != file.read_bytes():
                parser.error("Repackage LAND to include the current " + file.name)
    source = root / "tools/landcover-live/LandCoverLive.java"
    launch("javac", ["-encoding", "UTF-8", "-proc:none", "-cp", cp, "-d", output, source,
                     source.with_name("PublishedEditFixture.java")], output)
    launch("java", ["-Xmx3g", "-Dland.browser=" + str(args.browser).lower(), "-Dklab.data.directory=" + (output/"data").as_posix(), "-cp",
                    str(output) + os.pathsep + cp,
                    "org.integratedmodelling.klab.services.reasoner.internal.LandCoverLive", component, output], output)
    print("Verified results", output / "results.json", flush=True)


if __name__ == "__main__":
    main()
