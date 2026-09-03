from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import subprocess
from pathlib import Path
import tempfile
import zipfile


VERSION = "0.1.1-c2me027"
MOD_ID = "lithostitched-c2me-opencl-compat"
REPLACEMENTS = {
    "local/lsc2meopencl/LithostitchedOpenCLCompat.class",
    "local/lsc2meopencl/LithostitchedOpenCLCompatRegistrar.class",
    "local/lsc2meopencl/LithostitchedFastNoiseEmitter.class",
    "local/lsc2meopencl/LithostitchedFastNoiseEmitter$1.class",
    "local/lsc2meopencl/LithostitchedOpenCLCompatRegistrar027.class",
    "local/lsc2meopencl/GenericFastNoiseNodeOpenCLCEmitter.class",
}


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest().upper()


def build(base: Path, classes: Path, resources: Path, output: Path) -> None:
    with zipfile.ZipFile(base) as source:
        metadata = json.loads(source.read("fabric.mod.json"))
        if metadata.get("id") != MOD_ID:
            raise RuntimeError("Unexpected base mod id")
        resource_files = {
            path.relative_to(resources).as_posix(): path
            for path in resources.rglob("*") if path.is_file()
        }
        replacement_files = {
            path.relative_to(classes).as_posix(): path
            for path in classes.rglob("*.class")
        }
        if set(replacement_files) != REPLACEMENTS:
            raise RuntimeError(
                f"Unexpected class output: {sorted(replacement_files)}"
            )
        output.parent.mkdir(parents=True, exist_ok=True)
        with tempfile.NamedTemporaryFile(delete=False, dir=output.parent, suffix=".jar") as tmp:
            temporary = Path(tmp.name)
        try:
            with zipfile.ZipFile(temporary, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as target:
                skipped = set(replacement_files) | set(resource_files)
                for entry in source.infolist():
                    if entry.filename not in skipped:
                        target.writestr(entry, source.read(entry.filename))
                for name, path in sorted(resource_files.items()):
                    target.write(path, name)
                for name, path in sorted(replacement_files.items()):
                    target.write(path, name)
            os.replace(temporary, output)
        finally:
            temporary.unlink(missing_ok=True)


def compile_sources(project: Path, classpath: list[Path], javac: Path) -> Path:
    classes = project / "build/classes"
    if classes.exists():
        shutil.rmtree(classes)
    classes.mkdir(parents=True)
    sources = list((project / "src/main/java").rglob("*.java"))
    sources.extend((project / "local").rglob("*.java"))
    if not sources:
        raise RuntimeError("No Java sources found")
    missing = [path for path in classpath if not path.is_file()]
    if missing:
        raise FileNotFoundError("Missing classpath entries: " + ", ".join(map(str, missing)))
    subprocess.run([
        str(javac), "--release", "21", "-encoding", "UTF-8", "-proc:none",
        "-classpath", os.pathsep.join(map(str, classpath)),
        "-d", str(classes), *(str(source) for source in sources),
    ], check=True)
    return classes


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--classpath", action="append", default=[], type=Path)
    parser.add_argument(
        "--javac", type=Path,
        default=Path(r"C:\Program Files\Java\jdk-25.0.3\bin\javac.exe"),
    )
    args = parser.parse_args()
    project = Path(__file__).resolve().parent
    classes = (compile_sources(project, [path.resolve() for path in args.classpath], args.javac.resolve())
               if args.classpath else project / "build/classes")
    build(args.base.resolve(), classes, project / "src/main/resources", args.output.resolve())
    print(args.output.resolve())
    print("SHA-256=" + sha256(args.output.resolve()))


if __name__ == "__main__":
    main()
