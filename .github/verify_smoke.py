"""Validate fresh 1.20.1 development run logs, one loader and side at a time."""
import argparse
import re
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("loader", choices=("fabric", "forge"))
parser.add_argument("side", choices=("client", "server"))
parser.add_argument("log", type=Path)
args = parser.parse_args()
log = args.log.read_text(encoding="utf-8", errors="replace")
mod = r"\bneo_favorite_items\s+\d" if args.loader == "fabric" else r"(?:mod:neo_favorite_items\b|neo_favorite_items\.forge\.mixins\.json)"
ready = r"minecraft:textures/atlas/blocks\.png-atlas" if args.side == "client" else r"Done \([\d.,]+s\)!"
for pattern in (mod, ready):
    if not re.search(pattern, log):
        raise SystemExit(f"{args.log} missing {pattern}")
if re.search(r"Missing metadata in pack mod:neo_favorite_items|FileNotFoundException: neo_favorite_items:|"
             r"Mixin apply failed|MixinTransformerError|Failed to start the minecraft server|"
             r"Missing or unsupported mandatory dependencies|ModLoadingException|Crash report saved|Encountered an unexpected exception", log, re.I):
    raise SystemExit(f"Startup failed in {args.log}")
print(f"{args.loader} {args.side} startup verified")
