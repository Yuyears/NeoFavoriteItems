"""Check the 1.12.2 Forge archive and its core plugin."""
import json
from pathlib import Path
from zipfile import ZipFile

jar, = Path("build/result").glob("*.jar")
with ZipFile(jar) as archive:
    names = set(archive.namelist())
    assert len(names) == len(archive.namelist())
    meta, = json.loads(archive.read("mcmod.info"))
    assert meta["modid"] == "neo_favorite_items" and meta["mcversion"] == "1.12.2"
    version = meta["version"]
    assert version.startswith("1.12.2-")
    assert jar.name == f"neo_favorite_items-1.12.2-forge-{version[7:]}.jar"
    manifest = archive.read("META-INF/MANIFEST.MF").decode().replace("\r\n ", "")
    package = "mycraft/yuyears/neofavoriteitems/"
    assert "FMLCorePlugin: mycraft.yuyears.neofavoriteitems.bootstrap.Loading" in manifest
    assert "FMLCorePluginContainsFMLMod: true" in manifest
    assert version.encode() in archive.read(package + "legacy/Entry.class")
    assert json.loads(archive.read("pack.mcmeta"))["pack"]["pack_format"] == 3
    assert "LICENSE" in names
    for name in names:
        if name.endswith(".class"):
            assert name.startswith(package), name
            assert int.from_bytes(archive.read(name)[6:8], "big") == 52, name
    for root, pattern in [(Path("legacy/src/main/java"), "*.java"),
                          (Path("legacy/src/main/resources"), "*")]:
        for path in root.rglob(pattern):
            if path.is_file():
                relative = path.relative_to(root)
                if path.suffix == ".java":
                    relative = relative.with_suffix(".class")
                assert relative.as_posix() in names, relative
print(f"Verified {jar}")
