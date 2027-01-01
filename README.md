# Witchy Plushies

NeoForge 21.1.x mod for Minecraft 1.21.1, made for the **Witchy World 6** friends pack.

CurseForge: [witchy-plushies](https://www.curseforge.com/minecraft/mc-mods/witchy-plushies) (project ID `1925889`)

Each crew member gets a small placeable plushie textured with their Minecraft skin. The figure is a mini chibi player (about half a block tall), rotates to face whoever placed it, and squeaks with a bounce and particles when right-clicked.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x (developed and tested against **21.1.269**)
- Java 21

## Features

- Data-driven plushies: add a friend with one `players.json` entry
- Bundled skin textures so the mod works offline and on servers
- Creative tab: **Witchy Plushies**
- Crafting: matching wool + signature dye
- Rare witch drops (~2% per plushie per witch kill) via a global loot modifier
- Original synthesized squeak sound (no third-party samples)

## Current plushies

| Id | Display name | Discord name | Minecraft username | Crafting |
| --- | --- | --- | --- | --- |
| `scottishbob` | Scottishbob | Scottishbob | `scottishbob` | Blue wool + blue dye |
| `goldtoothpick` | he is back | he is back | `GoldToothPick` | Yellow wool + yellow dye |
| `eeouwh` | Eeouwh | Eeouwh | `Jouzekin` | Magenta wool + magenta dye |
| `red_region` | Red Region | Red Region | `Red_Region` | Red wool + red dye |

Item tooltips show the Discord name and Minecraft username, for example `Red Region (Red_Region)`.

## TODO: friends still missing usernames

Do **not** guess these names. Once a username is confirmed, add a `players` entry and refresh skins.

- **Starfish** — username unknown

These slots are also listed under `"todo"` in `src/main/resources/witchyplushies/players.json`.

## Adding a player

1. Append one object to the `players` array in `src/main/resources/witchyplushies/players.json`:

```json
{
  "id": "examplefriend",
  "display_name": "Example Friend",
  "discord_name": "Example Friend",
  "username": "ExactMinecraftName",
  "wool": "minecraft:red_wool",
  "dye": "minecraft:red_dye"
}
```

2. Refresh the bundled skin and generated resources:

```bash
python3 scripts/download_skins.py --force
python3 scripts/generate_resources.py
```

Or run `./scripts/refresh_skins.sh`.

3. Rebuild with `./gradlew build`.

`id` must be lowercase `[a-z0-9_]+`. `username` must be the real Minecraft account name.

## Refreshing skins

Skins are downloaded at development time and committed into the jar so gameplay never needs a skin lookup.

```bash
python3 -m pip install pillow
python3 scripts/download_skins.py --force
```

The script tries [mc-heads.net](https://mc-heads.net/skin/), Crafatar, then Minotar, converts legacy 64x32 skins to 64x64, writes face icons, and records slim/classic models in `src/main/resources/witchyplushies/skins.json`.

Commit the updated PNGs and `skins.json` after a refresh.

## Building

```bash
./gradlew build
```

The release jar is written to `build/libs/witchyplushies-1.0.0.jar`.

Dev runs:

```bash
./gradlew runClient
./gradlew runServer
```

## CurseForge publishing

The CurseForge project is [Witchy Plushies](https://www.curseforge.com/minecraft/mc-mods/witchy-plushies) (project ID `1925889`, slug `witchy-plushies`).

Publishing uses [mod-publish-plugin](https://modmuss50.github.io/mod-publish-plugin/). GitHub Actions builds every push and publishes on a version tag.

- Default project ID: `1925889` (from `gradle.properties`)
- Optional override: repository variable `CURSEFORGE_PROJECT_ID`
- Required for upload: repository secret `CURSEFORGE_TOKEN`

`CURSEFORGE_TOKEN` will be added later. Until that secret exists, tagged publishes will fail at the upload step.

Local publish (needs a real token):

```bash
CURSEFORGE_TOKEN=... ./gradlew publishMods
# Optional override:
CURSEFORGE_TOKEN=... CURSEFORGE_PROJECT_ID=1925889 ./gradlew publishMods
```

## License

MIT. See [LICENSE](LICENSE).
