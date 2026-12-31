"""Build a compile-only SRG API from pinned vanilla and Forge inputs."""
import hashlib
import lzma
import os
from pathlib import Path
import subprocess
import zipfile

tools = Path(__file__).parent
libs = Path("build/112lib")
libs.mkdir(parents=True, exist_ok=True)
for line in (tools / "dependencies.txt").read_text().splitlines():
    digest, name, url = line.split()
    path = libs / name
    if path.exists() and hashlib.sha256(path.read_bytes()).hexdigest() == digest:
        continue
    tmp = path.with_suffix(".part")
    subprocess.run(["curl", "-fsSL", "--retry", "3", "--max-time", "180", url, "-o", tmp], check=True)
    if hashlib.sha256(tmp.read_bytes()).hexdigest() != digest:
        raise SystemExit(f"Checksum mismatch for {name}")
    tmp.replace(path)

with zipfile.ZipFile(libs / "forge.jar") as forge:
    mappings = lzma.decompress(forge.read("deobfuscation_data-1.12.2.lzma"))
mapping = Path("build/mapping.srg")
mapping.write_bytes(mappings)
asm = os.pathsep.join(str(libs / f"asm{suffix}-9.7.1.jar") for suffix in ("", "-commons"))
subprocess.run(["java", "-cp", asm, tools / "Srg.java", mapping, "build/api112.jar",
                libs / "client.jar", libs / "forge.jar"], check=True)
