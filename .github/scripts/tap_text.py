#!/usr/bin/env python3
"""Tap the centre of the first UI element whose text/content-desc contains the query.

Usage: tap_text.py <substring>   (exits non-zero if not found)
"""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def sh(*args):
    return subprocess.run(args, capture_output=True, text=True)


def main():
    if len(sys.argv) < 2:
        return 2
    needle = sys.argv[1].lower()
    sh("adb", "shell", "uiautomator", "dump", "/sdcard/window.xml")
    dump = sh("adb", "exec-out", "cat", "/sdcard/window.xml")
    if dump.returncode != 0 or not dump.stdout:
        print("uiautomator dump failed", file=sys.stderr)
        return 1
    try:
        root = ET.fromstring(dump.stdout)
    except ET.ParseError as e:
        print(f"xml parse failed: {e}", file=sys.stderr)
        return 1
    nodes = list(root.iter("node"))

    def matches(node, exact):
        label = (node.get("text") or "") + " " + (node.get("content-desc") or "")
        label = label.strip().lower()
        return label == needle if exact else needle in label

    # Exact matches first (e.g. nav label "Sources" over the "No manga sources" heading).
    ordered = [n for n in nodes if matches(n, True)] + [n for n in nodes if matches(n, False)]
    for node in ordered:
        label = (node.get("text") or "") + " " + (node.get("content-desc") or "")
        bounds = node.get("bounds") or ""
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if not m:
            continue
        x1, y1, x2, y2 = (int(v) for v in m.groups())
        x, y = (x1 + x2) // 2, (y1 + y2) // 2
        print(f"tapping '{label.strip()}' at {x},{y}")
        sh("adb", "shell", "input", "tap", str(x), str(y))
        return 0
    print(f"not found: {needle}", file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
