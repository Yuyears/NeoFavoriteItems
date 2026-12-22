"""Select a version within one Minecraft tag namespace."""
import os
import re
import subprocess
from pathlib import Path

BASE = r"(?:0|[1-9]\d*)(?:\.(?:0|[1-9]\d*)){2}"


def git(*args):
    return subprocess.check_output(["git", *args], encoding="utf-8").strip()


def select(tags, fallback, bump, channel, custom="", retry=""):
    stable = [v for v in tags if re.fullmatch(BASE, v)]
    latest = max(stable, key=lambda v: tuple(map(int, v.split("."))), default=None)
    if retry:
        suffix = "" if channel == "release" else rf"-{channel}\.[1-9]\d*"
        if retry not in tags or not re.fullmatch(BASE + suffix, retry):
            raise ValueError("Retry requires an existing version matching the selected channel")
        return retry

    parts = list(map(int, (latest or fallback).split(".")))
    if bump == "custom":
        if not re.fullmatch(BASE, custom, re.ASCII):
            raise ValueError("Custom version must be X.Y.Z")
        if latest and list(map(int, custom.split("."))) <= parts:
            raise ValueError("Custom version must exceed the latest stable tag")
        base = custom
    else:
        index = ["major", "minor", "patch"].index(bump)
        parts[index] += 1
        parts[index + 1:] = [0] * (2 - index)
        base = ".".join(map(str, parts))
    if channel == "release":
        return base
    if channel == "dev":
        return f"{base}-dev.{os.environ['GITHUB_RUN_NUMBER']}"
    prefix = f"{base}-{channel}"
    numbers = [int(v[len(prefix)+1:]) for v in tags
               if v.startswith(prefix + ".") and v[len(prefix)+1:].isdigit()]
    return f"{prefix}.{max(numbers, default=int(prefix in tags)) + 1}"


if __name__ == "__main__":
    env = os.environ
    props = dict(line.split("=", 1) for line in Path("gradle.properties").read_text(encoding="utf-8").splitlines()
                 if line.startswith(("minecraft_version=", "mod_version=", "archives_base_name=")))
    mc = props["minecraft_version"]
    prefix = f"v{mc}-"
    tags = {tag[len(prefix):] for tag in git("tag", "--list", prefix + "*").splitlines()}
    retry = env.get("RETRY", "")
    channel = env.get("CHANNEL") or "dev"
    version = select(tags, props["mod_version"], env.get("BUMP") or "patch", channel, env.get("CUSTOM", ""), retry)
    tag = prefix + version
    if retry and git("rev-list", "-1", "refs/tags/" + tag) != git("rev-parse", "HEAD"):
        raise ValueError("The retry tag points to another commit")
    if not retry and version in tags:
        raise ValueError("Tag already exists")
    print(tag)
    with open(env["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        print(f"version={version}\nmc={mc}\ntag={tag}", file=output)
    if channel != "dev":
        previous = next((t for t in git("tag", "--merged", "HEAD", "--sort=-version:refname",
                                       "--list", prefix + "*").splitlines()
                         if t != tag and re.fullmatch(BASE, t[len(prefix):])), None)
        notes = git("log", "--no-merges", "--format=- %s (%h)", previous + "..HEAD" if previous else "HEAD")
        notes = notes or git("log", "-1", "--format=- %s (%h)")
        Path("build").mkdir(exist_ok=True)
        Path("build/notes.md").write_text(notes + "\n", encoding="utf-8")
        with open(env["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
            print(f"## {tag}\n", file=summary)
            for loader in ("fabric", "forge", "neoforge"):
                print(f"- {props['archives_base_name']}-{mc}-{loader}-{version}.jar", file=summary)
            print("\n### Changes\n\n" + notes, file=summary)
