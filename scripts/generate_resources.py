#!/usr/bin/env python3
"""Generate data-driven plushie resources from players.json."""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAYERS_JSON = ROOT / "src/main/resources/witchyplushies/players.json"
ASSETS = ROOT / "src/main/resources/assets/witchyplushies"
DATA = ROOT / "src/main/resources/data/witchyplushies"
NEOFORGE_LOOT = ROOT / "src/main/resources/data/neoforge/loot_modifiers"
MOD_ID = "witchyplushies"


def write_json(path: Path, payload: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")


def main() -> None:
    players = json.loads(PLAYERS_JSON.read_text(encoding="utf-8")).get("players", [])
    lang = {
        "itemGroup.witchyplushies": "Witchy Plushies",
        "subtitles.witchyplushies.plushie_squeak": "Plushie squeaks",
    }

    glm_entries = []

    write_json(
        ASSETS / "sounds.json",
        {
            "plushie_squeak": {
                "subtitle": "subtitles.witchyplushies.plushie_squeak",
                "sounds": [f"{MOD_ID}:plushie_squeak"],
            }
        },
    )

    write_json(
        ASSETS / "models/block/plushie.json",
        {
            "parent": "minecraft:block/block",
            "textures": {"particle": "minecraft:block/white_wool"},
        },
    )

    for player in players:
        player_id = player["id"]
        block_id = f"plushie_{player_id}"
        display = player["display_name"]
        wool = player.get("wool", "minecraft:white_wool")
        dye = player.get("dye", "minecraft:white_dye")

        lang[f"block.{MOD_ID}.{block_id}"] = f"{display} Plushie"
        lang[f"item.{MOD_ID}.{block_id}"] = f"{display} Plushie"

        write_json(
            ASSETS / f"blockstates/{block_id}.json",
            {
                "variants": {
                    "facing=north": {"model": f"{MOD_ID}:block/plushie"},
                    "facing=south": {"model": f"{MOD_ID}:block/plushie"},
                    "facing=west": {"model": f"{MOD_ID}:block/plushie"},
                    "facing=east": {"model": f"{MOD_ID}:block/plushie"},
                }
            },
        )

        write_json(
            ASSETS / f"models/item/{block_id}.json",
            {
                "parent": "minecraft:builtin/entity",
                "textures": {"particle": f"{MOD_ID}:item/{block_id}"},
                "gui_light": "front",
                "display": {
                    "gui": {
                        "rotation": [30, 225, 0],
                        "translation": [0, 1.5, 0],
                        "scale": [0.9, 0.9, 0.9],
                    },
                    "ground": {
                        "rotation": [0, 0, 0],
                        "translation": [0, 3, 0],
                        "scale": [0.5, 0.5, 0.5],
                    },
                    "fixed": {
                        "rotation": [0, 180, 0],
                        "translation": [0, 2, 0],
                        "scale": [0.8, 0.8, 0.8],
                    },
                    "thirdperson_righthand": {
                        "rotation": [75, 45, 0],
                        "translation": [0, 2.5, 0],
                        "scale": [0.4, 0.4, 0.4],
                    },
                    "firstperson_righthand": {
                        "rotation": [0, 45, 0],
                        "translation": [0, 2.0, 0],
                        "scale": [0.5, 0.5, 0.5],
                    },
                },
            },
        )

        write_json(
            DATA / f"recipe/{block_id}.json",
            {
                "type": "minecraft:crafting_shapeless",
                "category": "misc",
                "ingredients": [{"item": wool}, {"item": dye}],
                "result": {"id": f"{MOD_ID}:{block_id}", "count": 1},
            },
        )

        write_json(
            DATA / f"loot_table/blocks/{block_id}.json",
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "bonus_rolls": 0.0,
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                        "entries": [{"type": "minecraft:item", "name": f"{MOD_ID}:{block_id}"}],
                        "rolls": 1.0,
                    }
                ],
                "random_sequence": f"{MOD_ID}:blocks/{block_id}",
            },
        )

        modifier_name = f"witch_drop_{player_id}"
        glm_entries.append(f"{MOD_ID}:{modifier_name}")
        write_json(
            DATA / f"loot_modifiers/{modifier_name}.json",
            {
                "type": f"{MOD_ID}:witch_plushie_drop",
                "conditions": [
                    {
                        "condition": "neoforge:loot_table_id",
                        "loot_table_id": "minecraft:entities/witch",
                    }
                ],
                "chance": 0.02,
                "item": f"{MOD_ID}:{block_id}",
            },
        )

    write_json(ASSETS / "lang/en_us.json", lang)
    write_json(NEOFORGE_LOOT / "global_loot_modifiers.json", {"replace": False, "entries": glm_entries})
    print(f"Generated resources for {len(players)} plushie(s)")


if __name__ == "__main__":
    main()
