"""Build a local OptiCores 1.1.1 compatibility copy for Sodium 0.8.13 from the installed JARs."""
import argparse
import json
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile


def only(directory, pattern):
    matches = list(directory.glob(pattern))
    if len(matches) != 1:
        raise ValueError(f"Expected one {pattern} in {directory}, found {len(matches)}")
    return matches[0]


def build(instance, output):
    mods = instance / "mods"
    original = only(mods, "*Opticores-1.1.1+1.21.1.jar")
    sodium = only(mods, "*sodium-fabric-0.8.13+mc1.21.1.jar")
    api = only(mods, "fabric-api-*.jar")
    profile = json.loads((instance / (instance.name + ".json")).read_text(encoding="utf-8-sig"))
    versions = {lib["name"].split(":")[1]: lib["name"].split(":")[2]
                for lib in profile["libraries"] if lib["name"].startswith("net.fabricmc:")}
    loader = versions["fabric-loader"]
    minecraft = instance / f".fabric/remappedJars/minecraft-1.21.1-{loader}/client-intermediary.jar"
    libraries = instance.parents[1] / "libraries/net/fabricmc"
    fabric = [libraries / name / versions[name] / f"{name}-{versions[name]}.jar"
              for name in ("fabric-loader", "sponge-mixin")]
    target = "com/example/opticore/mixin/sodium/MixinSodiumBlockRenderer.class"
    source = Path(__file__).with_name("MixinSodiumBlockRenderer.java")
    javac = Path(os.environ["JAVA_HOME"]) / "bin/javac" if "JAVA_HOME" in os.environ else "javac"
    output.mkdir(parents=True, exist_ok=True)
    result = output / "Opticores-1.1.1+1.21.1-plaincraft-sodium0813.jar"
    with TemporaryDirectory() as work, ZipFile(original) as upstream:
        meta = json.loads(upstream.read("fabric.mod.json"))
        if meta["id"] != "opticores" or meta["version"] != "1.1.1" or target not in upstream.namelist():
            raise ValueError("Expected the unmodified OptiCores 1.1.1 release")
        renderer = Path(work) / "renderer.jar"
        with ZipFile(api) as bundle:
            renderer.write_bytes(bundle.read(next(name for name in bundle.namelist()
                                                  if name.startswith("META-INF/jars/fabric-renderer-api-v1-"))))
        dependencies = os.pathsep.join(map(str, (original, sodium, renderer, minecraft, *fabric)))
        subprocess.run([javac, "-proc:none", "--release", "21", "-encoding", "UTF-8",
                        "-cp", dependencies, "-d", work, source], check=True)
        meta["version"] = "1.1.1+plaincraft.sodium0813"
        patched = {target: (Path(work) / target).read_bytes(),
                   "fabric.mod.json": json.dumps(meta, indent=2, ensure_ascii=False).encode()}
        with ZipFile(result, "w") as archive:
            for entry in upstream.infolist():
                data = patched[entry.filename] if entry.filename in patched else upstream.read(entry)
                archive.writestr(entry, data)
    print(result)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("instance", type=Path)
    parser.add_argument("--output", type=Path, default=Path("build/opticores"))
    args = parser.parse_args()
    build(args.instance.resolve(), args.output)
