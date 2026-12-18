#!/usr/bin/env python3
"""Verify V33 entry references, source fidelity and optional APK asset integrity."""
from hashlib import sha256
from html.parser import HTMLParser
from pathlib import Path
import sys
from urllib.parse import urlsplit
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
game = root / "app/src/main/assets/game"
expected = "7d646c5ec9b50866a9f9af40c7805dbb98a67ff9bc09a5a4594f7e2824596f3d"
planet = root / "app/src/main/res/drawable-nodpi/migration_planet.png"
assert sha256((game / "assets/main-a1g9aLhN.js").read_bytes()).hexdigest() == expected
assert sha256(planet.read_bytes()).hexdigest() == "7ad0a320dfc55ef3462ed85ea460f118eaf574be0c6e6f69ff6e679a23b14d0b"

class References(HTMLParser):
    references = []
    def handle_starttag(self, tag, attrs):
        for key, value in attrs:
            if key in ("src", "href") and value:
                info = urlsplit(value)
                if info.scheme == "data":
                    continue
                assert not info.scheme and not info.netloc and not info.path.startswith("/"), value
                assert (game / info.path).is_file(), value
                self.references.append(value)

parser = References()
parser.feed((game / "index.html").read_text())
paths = sorted(p for p in game.rglob("*") if p.is_file())
if len(sys.argv) > 1:
    with ZipFile(sys.argv[1]) as apk:
        assert apk.testzip() is None
        packaged = {n.removeprefix("assets/game/") for n in apk.namelist() if n.startswith("assets/game/") and not n.endswith("/")}
        assert packaged == {p.relative_to(game).as_posix() for p in paths}
        for p in paths:
            assert p.read_bytes() == apk.read("assets/game/" + p.relative_to(game).as_posix()), p
print(f"{len(paths)} offline assets, {len(parser.references)} local HTML references, V33 and original icon immutable; APK match: {len(sys.argv) > 1}")
