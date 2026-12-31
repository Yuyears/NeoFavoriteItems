"""Validate fresh 1.21.1 development run logs, one loader and side at a time."""
import argparse
import re
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("loader", choices=("fabric", "neoforge"))
parser.add_argument("side", choices=("client", "server"))
parser.add_argument("log", type=Path)
args = parser.parse_args()
log = args.log.read_text(encoding="utf-8", errors="replace")
mod = r"\bneo_favorite_items\s+\d" if args.loader == "fabric" else r"\(neo_favorite_items\)"
ready = r"minecraft:textures/atlas/gui.png-atlas" if args.side == "client" else r"Done \([\d.,]+s\)!"
for pattern in (mod, ready):
    if not re.search(pattern, log):
        raise SystemExit(f"{args.log} missing {pattern}")
if re.search(r"Mixin apply failed|MixinTransformerError|Failed to start the minecraft server|"
             r"Missing or unsupported mandatory dependencies|ModLoadingException|Crash report saved|Encountered an unexpected exception", log, re.I):
    raise SystemExit(f"Startup failed in {args.log}")
print(f"{args.loader} {args.side} startup verified")
