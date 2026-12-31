"""Check a Forge 1.12.2 console log from a fresh launch."""
import argparse
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("loader", choices=("forge",))
parser.add_argument("side", choices=("client", "server"))
parser.add_argument("log", type=Path)
args = parser.parse_args()
log = args.log.read_text(encoding="utf-8", errors="replace")
markers = ["[NFI] 1.12.2-", "ready on " + args.side.upper(),
           "Done (" if args.side == "server" else "successfully loaded"]
for marker in markers:
    if marker not in log:
        raise SystemExit(f"Missing {marker} in {args.log}")
for marker in ("coreDegraded=true", "VerifyError", "NoClassDefFoundError", "LoaderException", "Encountered an unexpected exception"):
    if marker in log:
        raise SystemExit(f"{marker} in {args.log}")
print(f"Forge {args.side} startup verified")
