"""Build local Swinging Lanterns and SELeafCulling copies for Sodium 0.8.13 on Fabric 1.21.1."""
import argparse
from hashlib import sha256
import json
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile


TOOLS = Path(__file__).resolve().parent
OUTPUT = TOOLS.parents[1] / "build/render-hotpaths"
LANTERN_MIXIN = "dev/rilith/swinginglanterns/mixin/client/sodium/SodiumLevelSliceMixin.class"
LEAF_MIXIN = "com/sumirelabs/sodiumleafculling/mixins/BlockOcclusionCacheMixin.class"


def release(directory, pattern, mod_id, version, digest):
    matches = list(directory.glob(pattern))
    if len(matches) != 1:
        raise ValueError(f"Expected one {pattern} in {directory}, found {len(matches)}")
    path = matches[0].resolve()
    with ZipFile(path) as jar:
        meta = json.loads(jar.read("fabric.mod.json"))
    if (meta["id"], meta["version"]) != (mod_id, version) or sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError(f"Unexpected {mod_id} build. Recheck the target bytecode before patching {path}")
    return path


def patch(original, target, work):
    result = work / f"{original.stem}-plaincraft-hotpaths.jar"
    replacement = (work / target).read_bytes()
    if b"CallbackInfoReturnable" in replacement:
        raise ValueError(f"Unexpected callback allocation in {target}")
    with ZipFile(original) as upstream, ZipFile(result, "w") as archive:
        if upstream.namelist().count(target) != 1:
            raise ValueError(f"Expected a single {target} in {original}")
        archive.comment = upstream.comment
        for entry in upstream.infolist():
            archive.writestr(entry, replacement if entry.filename == target else upstream.read(entry))
    with ZipFile(original) as upstream, ZipFile(result) as archive:
        changed = [name for name in upstream.namelist() if archive.read(name) != upstream.read(name)]
        if archive.namelist() != upstream.namelist() or changed != [target]:
            raise ValueError(f"Unexpected archive changes in {result}")
    return result


def build(instance, originals, output):
    mods = instance / "mods"
    if output.is_relative_to(instance):
        raise ValueError("Choose an output directory outside the game instance")
    # Pin the inspected bytecode, including the delegation, neighbor position field,
    # short-circuit branch, original mixins and their helper implementations.
    sodium = release(mods, "*sodium-fabric-0.8.13+mc1.21.1.jar", "sodium", "0.8.13+mc1.21.1",
                     "3d43c14985a4deb19c654aad3393b454cf57e1ebcbba86c4ae6a98dfc60eca2d")
    lanterns = release(originals, "swinginglanterns-1.21.1-1.5.0.jar", "swinginglanterns", "1.21.1-1.5.0",
                       "81fc65caf9014b8d778c165d168ca827e3926e99516f9d69b338540d87438c89")
    leaves = release(originals, "seleafculling-fabric-4.2.0+1.21.1.jar", "seleafculling", "4.2.0",
                     "88e141cf4fe06a7dbe8d9b45a30db5e2867944c35fccc5d461991ab6bcabbadf")

    profile = json.loads((instance / (instance.name + ".json")).read_text(encoding="utf-8-sig"))
    libraries = instance.parents[1] / "libraries"
    dependencies = {}
    for item in profile["libraries"]:
        group, name, version, *_ = item["name"].split(":")
        if group in ("net.fabricmc", "org.ow2.asm"):
            dependencies[name] = libraries / group.replace(".", "/") / name / version / f"{name}-{version}.jar"
    loader = dependencies["fabric-loader"]
    mixin = dependencies["sponge-mixin"]
    asm = [path for name, path in dependencies.items() if name.startswith("asm")]
    minecraft = instance / f".fabric/remappedJars/minecraft-1.21.1-{loader.parent.name}/client-intermediary.jar"
    bin_dir = Path(os.environ["JAVA_HOME"]) / "bin" if "JAVA_HOME" in os.environ else Path()
    output.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory(dir=output) as staging:
        work = Path(staging)
        extras = work / "mixinextras.jar"
        with ZipFile(loader) as bundle:
            extras.write_bytes(bundle.read("META-INF/jars/mixinextras-fabric-0.5.5.jar"))
        # Fabric's service provider must precede Sponge's LaunchWrapper provider.
        runtime = [loader, mixin, extras, *asm, sodium, minecraft]
        compile_path = os.pathsep.join(map(str, [*runtime, lanterns, leaves]))
        sources = [TOOLS / Path(target).with_suffix(".java").name for target in (LANTERN_MIXIN, LEAF_MIXIN)]
        subprocess.run([bin_dir / "javac", f"-J-Djava.io.tmpdir={work}", "-proc:none", "--release", "21",
                        "-encoding", "UTF-8", "-cp", compile_path, "-d", work, *sources, TOOLS / "VerifyMixins.java"],
                       cwd=work, check=True)
        results = [patch(lanterns, LANTERN_MIXIN, work), patch(leaves, LEAF_MIXIN, work)]
        verify_path = os.pathsep.join(map(str, [*runtime, *results, work]))
        subprocess.run([bin_dir / "java", f"-Djava.io.tmpdir={work}", "-cp", verify_path, "VerifyMixins"],
                       cwd=work, check=True)
        for result in results:
            print(result.replace(output / result.name))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("instance", type=Path)
    parser.add_argument("--originals", type=Path, help="Directory containing both upstream JARs (default: instance/mods)")
    parser.add_argument("--output", type=Path, default=OUTPUT)
    args = parser.parse_args()
    build(args.instance.resolve(), args.originals or args.instance / "mods", args.output.resolve())
