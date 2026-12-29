#!/usr/bin/env python3
"""Turn IMAGE-LICENSES.md into app/src/main/assets/credits.txt, shown in the app's Credits screen.

Run after every change to IMAGE-LICENSES.md:  python3 tools/make_credits.py
"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "IMAGE-LICENSES.md"
OUT = ROOT / "app" / "src" / "main" / "assets" / "credits.txt"


def plain(text: str) -> str:
    text = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", lambda m: m.group(1) if m.group(1) == m.group(2) else f"{m.group(1)} ({m.group(2)})", text)
    text = re.sub(r"<(https?://[^>]+)>", r"\1", text)
    return text.replace("**", "").replace("`", "")


def main() -> None:
    out = []
    for line in SRC.read_text(encoding="utf-8").splitlines():
        if line.startswith("# "):
            continue
        if line.startswith("## "):
            out.append("")
            out.append("## " + plain(line[3:]))
        elif line.startswith("|"):
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if set("".join(cells)) <= set("-: "):
                continue
            if cells[0] in ("File", "Pictogram", "Photo", "Title"):
                continue
            out.append("- " + " · ".join(plain(c) for c in cells if c))
        elif line.strip():
            out.append(plain(line.strip()))
    OUT.write_text("\n".join(out).strip() + "\n", encoding="utf-8")
    print(f"wrote {OUT.relative_to(ROOT)} ({len(out)} lines)")


if __name__ == "__main__":
    main()
