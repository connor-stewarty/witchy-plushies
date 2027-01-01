#!/usr/bin/env python3
"""Download and bundle Minecraft skins for Witchy Plushies.

Reads src/main/resources/witchyplushies/players.json and writes:
  src/main/resources/assets/witchyplushies/textures/entity/plushie/<id>.png
  src/main/resources/witchyplushies/skins.json  (slim/classic flags)

Usage:
  python3 scripts/download_skins.py
  python3 scripts/download_skins.py --force
"""

from __future__ import annotations

import argparse
import base64
import json
import sys
import urllib.error
import urllib.request
from io import BytesIO
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PLAYERS_JSON = ROOT / "src/main/resources/witchyplushies/players.json"
SKINS_JSON = ROOT / "src/main/resources/witchyplushies/skins.json"
TEXTURE_DIR = ROOT / "src/main/resources/assets/witchyplushies/textures/entity/plushie"
ITEM_DIR = ROOT / "src/main/resources/assets/witchyplushies/textures/item"
USER_AGENT = "WitchyPlushies/1.0 (https://github.com/connor-stewarty/witchy-plushies)"

SKIN_URLS = [
    "https://mc-heads.net/skin/{username}",
    "https://crafatar.com/skins/{username}",
    "https://minotar.net/skin/{username}",
]


def http_get(url: str) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read()


def load_players() -> list[dict]:
    data = json.loads(PLAYERS_JSON.read_text(encoding="utf-8"))
    return list(data.get("players", []))


def fetch_skin(username: str) -> Image.Image:
    errors: list[str] = []
    for template in SKIN_URLS:
        url = template.format(username=username)
        try:
            payload = http_get(url)
            image = Image.open(BytesIO(payload)).convert("RGBA")
            if image.size[0] < 64 or image.size[1] < 32:
                raise ValueError(f"unexpected skin size {image.size}")
            print(f"  downloaded {username} from {url} ({image.size[0]}x{image.size[1]})")
            return image
        except (urllib.error.URLError, urllib.error.HTTPError, ValueError, OSError) as exc:
            errors.append(f"{url}: {exc}")
    raise RuntimeError(f"Could not download skin for {username}:\n  " + "\n  ".join(errors))


def convert_legacy_skin(image: Image.Image) -> Image.Image:
    """Convert a 64x32 legacy skin to the modern 64x64 layout."""
    if image.size == (64, 64):
        return image
    if image.size != (64, 32):
        image = image.resize((64, 64 if image.size[1] >= 64 else 32), Image.NEAREST)
        if image.size == (64, 64):
            return image

    converted = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    converted.paste(image, (0, 0))

    def copy_rect(src_x: int, src_y: int, dst_x: int, dst_y: int, width: int, height: int, mirror_x: bool) -> None:
        region = converted.crop((src_x, src_y, src_x + width, src_y + height))
        if mirror_x:
            region = region.transpose(Image.FLIP_LEFT_RIGHT)
        converted.paste(region, (dst_x, dst_y))

    # Mirror the classic right limbs onto the modern left-limb slots.
    copy_rect(4, 16, 20, 48, 4, 4, True)   # left leg top
    copy_rect(8, 16, 24, 48, 4, 4, True)   # left leg bottom
    copy_rect(0, 20, 24, 52, 4, 12, True)  # left leg outer
    copy_rect(4, 20, 20, 52, 4, 12, True)  # left leg front
    copy_rect(8, 20, 16, 52, 4, 12, True)  # left leg inner
    copy_rect(12, 20, 28, 52, 4, 12, True) # left leg back
    copy_rect(44, 16, 36, 48, 4, 4, True)  # left arm top
    copy_rect(48, 16, 40, 48, 4, 4, True)  # left arm bottom
    copy_rect(40, 20, 40, 52, 4, 12, True) # left arm outer
    copy_rect(44, 20, 36, 52, 4, 12, True) # left arm front
    copy_rect(48, 20, 32, 52, 4, 12, True) # left arm inner
    copy_rect(52, 20, 44, 52, 4, 12, True) # left arm back
    return converted


def lookup_slim(username: str) -> bool | None:
    try:
        profile = json.loads(http_get(f"https://api.mojang.com/users/profiles/minecraft/{username}").decode("utf-8"))
        uuid = profile["id"]
        session = json.loads(http_get(f"https://sessionserver.mojang.com/session/minecraft/profile/{uuid}").decode("utf-8"))
        for prop in session.get("properties", []):
            if prop.get("name") != "textures":
                continue
            decoded = json.loads(base64.b64decode(prop["value"]))
            metadata = decoded.get("textures", {}).get("SKIN", {}).get("metadata", {})
            return metadata.get("model") == "slim"
        return False
    except Exception as exc:  # noqa: BLE001 - network lookups are best-effort
        print(f"  warning: could not read slim metadata for {username}: {exc}")
        return None


def detect_slim_from_image(image: Image.Image) -> bool:
    # Classic 4px arms paint the unused 4th column; slim 3px arms leave it transparent.
    if image.size[1] < 64:
        return False
    probe_points = [(54, 20), (55, 20), (54, 26), (46, 52)]
    transparent = 0
    for x, y in probe_points:
        if image.getpixel((x, y))[3] < 16:
            transparent += 1
    return transparent >= 3


def write_face_icon(skin: Image.Image, dest: Path) -> None:
    face = skin.crop((8, 8, 16, 16)).resize((16, 16), Image.NEAREST)
    hat = skin.crop((40, 8, 48, 16)).resize((16, 16), Image.NEAREST)
    icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    icon.paste(face, (0, 0))
    icon.alpha_composite(hat)
    dest.parent.mkdir(parents=True, exist_ok=True)
    icon.save(dest)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--force", action="store_true", help="Re-download even if a bundled skin already exists")
    args = parser.parse_args()

    TEXTURE_DIR.mkdir(parents=True, exist_ok=True)
    ITEM_DIR.mkdir(parents=True, exist_ok=True)

    skins_meta: dict[str, dict] = {}
    if SKINS_JSON.exists():
        skins_meta = json.loads(SKINS_JSON.read_text(encoding="utf-8"))

    players = load_players()
    missing = [
        player["id"]
        for player in players
        if not (TEXTURE_DIR / f"{player['id']}.png").exists()
    ]
    offline_ok = not args.force and not missing and SKINS_JSON.exists()

    for player in players:
        player_id = player["id"]
        username = player["username"]
        texture_path = TEXTURE_DIR / f"{player_id}.png"
        icon_path = ITEM_DIR / f"plushie_{player_id}.png"

        if texture_path.exists() and not args.force:
            print(f"Keeping existing skin for {player_id} ({texture_path})")
            skin = Image.open(texture_path).convert("RGBA")
        else:
            print(f"Refreshing skin for {player_id} ({username})")
            skin = convert_legacy_skin(fetch_skin(username))
            skin.save(texture_path)
            print(f"  wrote {texture_path}")

        write_face_icon(skin, icon_path)

        if offline_ok and player_id in skins_meta:
            slim = bool(skins_meta[player_id].get("slim", False))
        else:
            slim = lookup_slim(username)
            if slim is None:
                slim = detect_slim_from_image(skin)
        skins_meta[player_id] = {
            "username": username,
            "slim": bool(slim),
            "texture": f"witchyplushies:textures/entity/plushie/{player_id}.png",
        }
        print(f"  model: {'slim' if slim else 'classic'}")

    SKINS_JSON.write_text(json.dumps(skins_meta, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {SKINS_JSON}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
