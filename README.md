![Hammers & Enchantments](docs/banner.png)

# Hammers & Enchantments

A **vanilla+** NeoForge mod for Minecraft **26.3** that combines:

1. **Hammers** that mine 3x3 up to 5x5x5 – a fork of [Just Hammers](https://github.com/nanite/JustHammers)
   by **ErrorMikey / Nanite**, reworked so every block of the area is mined exactly like a block you mine by hand:
   XP, Fortune, Silk Touch and every enchantment apply to **each** block.
2. **44 new enchantments**, written from scratch and balanced for hardcore survival
   ([full list](docs/ENCHANTMENTS.md)).
3. The **Ascension Tome**, a rare loot item that pushes one enchantment one level above its maximum.

## Screenshots

| Destructor Hammer (5x5x5) | Vein Miner | Lumberjack |
|---|---|---|
| ![Hammer](docs/gifs/hammer.gif) | ![Vein Miner](docs/gifs/vein_miner.gif) | ![Lumberjack](docs/gifs/lumberjack.gif) |

| Hammer area preview | 5x5 mining (the obsidian is kept) |
|---|---|
| ![Outline](docs/screenshots/hammer_outline.png) | ![Mining](docs/screenshots/hammer_mining.png) |
| **Ascension Tomes** | **Enchantment descriptions on books** |
| ![Tomes](docs/screenshots/creative_tab_en.png) | ![Book](docs/screenshots/book_auto_smelt.png) |

## Hammers

| Tier | Area | Recipe core |
|------|------|-------------|
| Hammer | 3x3x1 | – |
| Impact Hammer | 3x3x3 | Impact Core |
| Reinforced Hammer | 5x5x1 | Reinforced Core |
| Reinforced Impact Hammer | 5x5x3 | Reinforced Impact Core |
| Destructor Hammer | 5x5x5 | Destruction Core |

- Stone, iron, gold, diamond and netherite versions. **Sneak** to mine a single block.
- Hammers never break: they stop at 1 durability and can be repaired with their material in a crafting grid or anvil.
- **Safety rule**: aiming at stone never one-shots the obsidian next to it, but aiming at obsidian still mines all
  the obsidian around (config `hardnessSafety`).
- Chests, furnaces and other blocks with an inventory are never broken by the area.
- Hammer-only enchantments: **Crushing**, **Disposal**, **Selective**. Vein Miner also works on hammers (sneak).

## Enchantments

Melee, ranged, armour, tools, movement, shield and trident enchantments – see [docs/ENCHANTMENTS.md](docs/ENCHANTMENTS.md).
Some highlights: **Vein Miner** (detects modded ores), **Auto Smelt** (ores give the furnace XP, works with Fortune, toggle key N),
**Magnetism**, **Lumberjack**, **Last Stand**, **Wall Grip**. Fortune and Looting also give +15% XP per level.

Descriptions in English, French, Italian, Spanish and German, compatible with *Enchantment Descriptions*.

## Configuration

- Gameplay (decided by the server): `<world>/serverconfig/hammersenchantments-synced.toml`
  (copy it to `defaultconfigs/` in a modpack).
- Client: `config/hammersenchantments-client.toml`.
- Most balance data is in datapack-editable files: enchantments (`data/hammersenchantments/enchantment/`),
  crushing table (`data_maps/item/crushing.json`), tags (`vein_mineable`, `hammer_disposable`,
  `ascension_blacklist`, ...).

## Building

Requirements: **Java 25** (Gradle downloads it automatically if missing).

```
./gradlew build                 # jar in build/libs/
./gradlew runClient             # play-test
./gradlew runGameTestServer     # 59 automated in-game tests
./gradlew runClientAutoTest     # the client plays by itself: /enchant checks + screenshots
./gradlew runRecordClips        # the client plays short scenes and saves the frames,
sh tools/make_gifs.sh           # ... turned into docs/gifs/*.gif (needs ffmpeg)
```

## Credits & licence

- **Just Hammers** – original hammer code by [ErrorMikey](https://github.com/ErrorMikey) /
  [Nanite](https://github.com/nanite), licensed GPLv3. This project is a fork of it.
- **Hammer textures** by [Rid](https://github.com/Ridanisaurus/), from Just Hammers.
- Some enchantment *ideas* were inspired by the public description of *Enchantments Reforged*. No code, text or
  asset from that mod is used: every enchantment here is an original implementation with its own balance.
- Translations from Just Hammers: pt_BR (PrincessStellar), zh_CN (shenyx110), uk_UA.

This mod is licensed under the **GNU General Public License v3.0** – see [LICENSE](LICENSE).
Changes compared to Just Hammers are listed in the [CHANGELOG](CHANGELOG.md).
