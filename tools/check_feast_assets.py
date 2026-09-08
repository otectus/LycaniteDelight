#!/usr/bin/env python3
"""Compare feast datagen assets as JSON values; requires Python stdlib and Java 17.

Expected assets are generated in a temporary build directory. Shipped resources are read
only, so this also checks fresh Forge runData output without changing its formatting.
"""
from pathlib import Path
import json
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "build"
SHIPPED = ROOT / "src/generated/resources"


def main():
    BUILD.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="feast-check-", dir=BUILD) as temporary:
        scratch = Path(temporary)
        classes, expected = scratch / "classes", scratch / "resources"
        subprocess.run([
            "javac", "-encoding", "UTF-8", "-d", str(classes),
            str(ROOT / "src/main/java/com/lycanitedelight/content/block/FeastGeometry.java"),
            str(ROOT / "tools/GenerateFeastAssets.java"),
        ], check=True, cwd=ROOT)
        subprocess.run([
            "java", "-cp", str(classes), "GenerateFeastAssets", "--output", str(expected),
        ], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)
        errors, count = [], 0
        for path in sorted(expected.rglob("*.json")):
            relative = path.relative_to(expected)
            try:
                actual = json.loads((SHIPPED / relative).read_text(encoding="utf-8"))
                if actual != json.loads(path.read_text(encoding="utf-8")):
                    errors.append(f"Stale feast asset: {relative}")
            except (OSError, ValueError) as exc:
                errors.append(f"Cannot read {relative}: {exc}")
            count += 1
        if errors:
            raise SystemExit("\n".join(errors))
        print(f"PASS: {count} feast assets match shared Java geometry, UVs, states and loot.")


if __name__ == "__main__":
    main()
