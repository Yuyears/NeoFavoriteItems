"""Check compiled server references and the two production archives."""
import json
import re
from pathlib import Path
from zipfile import ZipFile


def check(condition, message):
    if not condition:
        raise SystemExit(message)


modules = ("common", "common-client", "fabric", "neoforge")
owners = {}
for module in modules:
    root = Path(module, "build/classes/java/main")
    files = list(root.rglob("*.class"))
    check(files, f"Missing {module} classes")
    for path in files:
        name = path.relative_to(root).with_suffix("").as_posix().encode()
        check(name not in owners, f"Duplicate class {name!r}")
        owners[name] = module

for name, module in owners.items():
    path = Path(module, "build/classes/java/main", name.decode() + ".class")
    data = path.read_bytes()
    if module == "common":
        for prefix in (b"net/minecraft/client/", b"com/mojang/blaze3d/", b"org/lwjgl/"):
            check(prefix not in data, f"{path} references {prefix!r}")
    allowed = {module, "common"}
    if module != "common":
        allowed.add("common-client")
    for ref in re.findall(rb"mycraft/yuyears/neofavoriteitems/[\w$/]+", data):
        check(ref not in owners or owners[ref] in allowed, f"{path} references {ref!r}")

jars = list(Path("build/result").glob("*.jar"))
check(len(jars) == 2, f"Unexpected release set {jars}")
for loader in ("fabric", "neoforge"):
    jar, = (p for p in jars if f"-{loader}-" in p.name)
    with ZipFile(jar) as archive:
        names = set(archive.namelist())
        check(len(names) == len(archive.namelist()), f"Duplicate entry in {jar}")
        check(archive.read("META-INF/MANIFEST.MF").startswith(b"Manifest-Version: 1.0"), jar)
        if loader == "fabric":
            meta = json.loads(archive.read("fabric.mod.json"))
            configs = meta["mixins"]
            version = meta["version"]
            check(meta["id"] == "neo_favorite_items", jar)
        else:
            meta = archive.read("META-INF/neoforge.mods.toml").decode()
            configs = re.findall(r'\[\[mixins\]\]\s*config\s*=\s*"([^"]+)"', meta)
            version = re.search(r'^version="([^"]+)"', meta, re.M)[1]
            check('modId="neo_favorite_items"' in meta, jar)
        check(jar.name.endswith(f"-{loader}-{version}.jar"), f"Bad version in {jar}")
        packaged = sorted(n for n in names if n.endswith(".mixins.json"))
        check(sorted(configs) == packaged and len(configs) == 3, f"Mixin registration mismatch in {jar}")
        for name in configs:
            config = json.loads(archive.read(name))
            for side in ("mixins", "client", "server"):
                for mixin in config.get(side, []):
                    entry = (config["package"] + "." + mixin).replace(".", "/") + ".class"
                    check(entry in names, f"Missing {entry} in {jar}")
        for module in ("common", "common-client", loader):
            compiled = Path(module, "build/classes/java/main")
            for path in compiled.rglob("*.class"):
                check(path.relative_to(compiled).as_posix() in names, f"Missing {path} in {jar}")
            root = Path(module, "build/resources/main")
            for path in root.rglob("*"):
                if path.is_file():
                    check(path.relative_to(root).as_posix() in names, f"Missing {path} in {jar}")
        print(f"Verified {jar}")
