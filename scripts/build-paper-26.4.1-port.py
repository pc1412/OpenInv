#!/usr/bin/env python3
"""Recompile the changed adapter and selector against an isolated Paper build 94.
The exact upstream 5.3.5 release provides unchanged classes and resources.
Run from any directory using Python 3 and JAVA_HOME pointing to JDK 25.
"""
import argparse
import hashlib
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("upstream_jar", type=Path)
parser.add_argument("paper_server", type=Path, help="Prepared local Paper 26.4.1 build 94 server directory")
parser.add_argument("output", type=Path)
args = parser.parse_args()
root = Path(__file__).resolve().parent.parent
original = args.upstream_jar.resolve()
server = args.paper_server.resolve()
out = args.output.resolve()
if out == original:
    parser.error("Output must differ from upstream")
expected = "7b37f3909a75dd8c1d81aed52fcf66cf16cc266dcdb607b3df600e7644d48c5e"
if hashlib.sha256(original.read_bytes()).hexdigest() != expected:
    parser.error("Upstream release SHA-256 mismatch")
paper = server / "versions/26.4.1/paper-26.4.1.jar"
if not paper.is_file():
    parser.error("Prepared Paper server jar missing")
if hashlib.sha256(paper.read_bytes()).hexdigest() != "65c04441484020f39c79ca2e9e325557b1d809e1e976b8f2a596fe07a7a35aa6":
    parser.error("Prepared Paper build 94 server SHA-256 mismatch")
javac = str(Path(os.environ["JAVA_HOME"]) / "bin/javac") if "JAVA_HOME" in os.environ else "javac"
cp = os.pathsep.join(map(str, [original, paper, *sorted((server / "libraries").rglob("*.jar"))]))
with tempfile.TemporaryDirectory() as tmp:
    tmp = Path(tmp)
    selector = root / "plugin/src/main/java/com/lishid/openinv/util/InternalAccessor.java"
    # The published jar already contains the relocated PlanarWrappers dependency.
    local_selector = tmp / "InternalAccessor.java"
    local_selector.write_text(selector.read_text().replace("com.github.jikoo.planarwrappers", "com.github.jikoo.openinv.lib.planarwrappers"))
    sources = sorted((root / "internal/paper26_4/src/main/java").rglob("*.java"))
    classes = tmp / "classes"
    classes.mkdir()
    subprocess.run([javac, "--release", "21", "-cp", cp, "-d", str(classes), *map(str, sources), str(local_selector)], check=True)
    changes = {f.relative_to(classes).as_posix(): f.read_bytes() for f in classes.rglob("*.class")}
    changes["LICENSE.txt"] = (root / "LICENSE.txt").read_bytes()
    changes["OPENINV-PORT-NOTICE.txt"] = (
        "OpenInv 5.3.5-1, unofficial pc1412 fork, modified 2027-01-01.\n"
        "Added Paper 26.4.1 build 94 adapter and exact-version selection.\n"
        "GPL-3.0; upstream authors and copyright retained.\n"
        "Corresponding source: https://github.com/pc1412/OpenInv/tree/5.3.5-1\n"
    ).encode()
    out.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(original) as src, zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as dst:
        yml = src.read("plugin.yml").decode()
        yml, n = re.subn(r"(?m)^version: 5\.3\.5$", "version: 5.3.5-1", yml)
        if n != 1:
            raise ValueError("Unexpected upstream plugin metadata")
        changes["plugin.yml"] = yml.encode()
        for item in src.infolist():
            if item.filename not in changes:
                dst.writestr(item, src.read(item.filename))
        for name, data in sorted(changes.items()):
            dst.writestr(name, data)
print(hashlib.sha256(out.read_bytes()).hexdigest(), out)
