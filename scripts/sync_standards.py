#!/usr/bin/env python3
"""Preview or apply shared standards updates to a generated project's AGENTS.md."""

import argparse
import difflib
from pathlib import Path
import re
import sys

from new_spring_boot import ROOT


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", type=Path, required=True, help="Generated project root")
    parser.add_argument("--apply", action="store_true", help="Write the update after reviewing the preview")
    args = parser.parse_args()
    target = args.project / "AGENTS.md"
    if target.is_symlink() or not target.is_file():
        parser.error("Expected a regular AGENTS.md in the project root")

    original = target.read_text(encoding="utf-8")
    headings = list(re.finditer(r"^## (.+)$", original, re.MULTILINE))
    managed = ["团队通用规范", "Java 服务规范", "DDD 领域模型", "项目专属约定"]
    names = [heading.group(1) for heading in headings]
    if any(names.count(name) != 1 for name in managed):
        parser.error("Expected the current generated AGENTS.md headings exactly once")
    start = names.index(managed[0])
    end = start + len(managed) - 1
    if names[start:end + 1] != managed:
        parser.error("Shared headings contain custom sections or are out of order. Merge manually.")

    templates = ROOT / "templates"
    common = (templates / "common/AGENTS.md").read_text(encoding="utf-8").strip()
    java, separator, _ = (templates / "spring_boot/AGENTS.md").read_text(
        encoding="utf-8"
    ).partition("\n## 项目专属约定\n")
    if not separator:
        parser.error("The Java template has no project-specific section marker")
    updated = original[:headings[start].start()] + common + "\n\n" + java.strip() + "\n\n" + original[headings[end].start():]
    if updated == original:
        print("Shared standards are already current.")
    elif args.apply:
        target.write_text(updated, encoding="utf-8")
        print(f"Updated {target}")
    else:
        sys.stdout.writelines(difflib.unified_diff(
            original.splitlines(keepends=True),
            updated.splitlines(keepends=True),
            fromfile="current/AGENTS.md",
            tofile="updated/AGENTS.md",
        ))


if __name__ == "__main__":
    main()
