# Hammers & Enchantments – Changelog

All notable changes compared to the original **Just Hammers** (ErrorMikey / Nanite, GPLv3,
upstream commit `faa8833`, version 26.3.0.1) are listed here, as required by the GPLv3.

## [1.3.2] for Fabric (Minecraft 1.21.1) – 2026-12-14

### Fixed
* The game no longer crashes on startup ("PlayerMixin ... Scanned 0 target(s)"): one mixin target was not remapped in
  the release jar. Every earlier Fabric 1.21.1 version (1.1.1 to 1.3.1) had this crash.

## [1.3.1] for Fabric (Minecraft 1.21.1) – 2026-12-14

### Changed
* Works with Fabric Loader 0.19.5 and newer (it needed 0.20.1 before).

## [1.3.0] for Fabric (Minecraft 1.21.1) – 2026-12-13

### Added
* 4 enchantments for **shears** (48 enchantments in total), in the enchanting table, from villagers and in loot:
  * **Abundance** (I-III): shearing a sheep gives 0 to 1 more wool per level;
  * **Area Shearing** (I-II): also shears the sheep around the target (2.5 / 4.5 blocks), 1 durability per extra
    sheep;
  * **Rainbow** (I): every sheared wool gets a random color;
  * **Shepherd's Wisdom** (I-II): each sheared sheep gives a little XP (1-2 / 2-4), enough to keep Mending going.
  * Abundance and Rainbow also work with shears in a dispenser. Shears from other mods work too (`#c:tools/shear`).
  * Each one can be turned off in the config like the others, and they are translated in all 9 languages.
* The Collector advancement now asks for all 48 enchantments.

### Fixed
* The mod now only loads on Minecraft 1.21.1. Before, Fabric also accepted it on 1.21.2 to 1.21.11, where it
  cannot work (the game crashed instead of showing a clear message).

## [1.2.0] for Fabric (Minecraft 1.21.1) – 2026-12-07

Same changes as 1.2.0 for NeoForge 1.21.1 (the hammer advancements use Fabric's `fabric:load_conditions`, like
the recipes).

### Added
* **Advancements**: a new "Hammers & Enchantments" tab (key L) with 14 advancements:
  * hammers: First Strike (craft a hammer), Beating Heart (a core), Demolisher (a Destructor Hammer), Force of Nature
    (the Netherite Destructor Hammer, challenge) and Construction Site (125 blocks in a single swing);
  * enchantments: New Horizons (any enchantment of the mod), Forgotten Treasure (a treasure enchantment), Saved by a
    Hair (Last Stand), Bloodthirst (Vampirism), Beyond the Maximum and Summit (one, then two Ascension Tomes on the
    same item), Whole Vein (32 blocks with Vein Miner), Timber! (64 logs with Lumberjack) and Collector (all 44
    enchantments, challenge).
  * The hammer advancements are hidden when `hammers = false`. Translated in all 9 languages.
  * New advancement trigger `hammersenchantments:feat` for datapacks, and enchantment tag `#hammersenchantments:all`.

## [1.1.1] for Fabric (Minecraft 1.21.1) – 2026-12-04

First Fabric version for Minecraft 1.21.1. Same hammers, 44 enchantments, Ascension Tome, balance, config options,
translations, JEI and EMI support as 1.1.1 for NeoForge 1.21.1 (including the 1.21.1 differences listed in
[1.0.2] for Minecraft 1.21.1). Differences:

### Requirements
* Fabric Loader 0.20.1+, **Fabric API** 0.116.18+ and **Forge Config API Port** 21.1.6+ (it reads and writes the
  same `.toml` config files as the NeoForge version). JEI or EMI for Fabric is optional.
* File name: `hammers-enchantments-fabric-<version>+mc1.21.1.jar`.

### Config
* No difference: same files and options as NeoForge 1.21.1 (`hammersenchantments-server.toml`,
  `hammersenchantments-startup.toml`, `hammersenchantments-client.toml` in `config/`).

### Datapacks (only matters if you edit the mod's data)
* Recipe and advancement conditions use Fabric's format:
  `"fabric:load_conditions": [{"condition": "hammersenchantments:hammers_enabled"}]` instead of `"neoforge:conditions"`.
* Loot modifiers stay in `data/<namespace>/loot_modifiers/`, same format, except that:
  * the NeoForge-only `neoforge:loot_table_id` condition is replaced by an optional `"loot_table": "<loot table id>"`
    field;
  * every file of the folder is loaded: there is no `data/neoforge/loot_modifiers/global_loot_modifiers.json` list.
    An optional `"priority"` field (default 1000, highest first) sets the order.
* The crushing table stays in `data/hammersenchantments/data_maps/item/crushing.json`, same format
  (`values`, `replace`, `remove`, `#tag` keys).

### Technical
* The NeoForge events used by the mod are replaced by Fabric API callbacks and mixins placed at the same spots in
  the game code, so the effects trigger at the same moment. Loot modifiers are applied to the same loot rolls as on
  NeoForge (not to the tables included by another table). The 63 automated in-game tests pass on Fabric.

## [1.1.1] for Minecraft 1.21.1 – 2026-12-04

### Added
* Optional **EMI** integration: each Ascension Tome is shown separately in the EMI item list, one per enchantment,
  like with JEI. Disabled enchantments and features are hidden from EMI too. (EMI does not exist for Minecraft 26.x
  yet, so the 26.x versions only have the JEI integration.)

## [1.1.0] for Minecraft 1.21.1 – 2026-12-04

Same changes as 1.1.0 for 26.3. No new gameplay difference with 26.3 (the 1.21.1 differences listed in
[1.0.2] for Minecraft 1.21.1 still apply). Only the way it works inside differs:
* Librarian books of a disabled enchantment are blocked by their own check (1.21.1 librarians pick their book
  themselves, not through the loot function used on 26.3). Same result: they never sell it.

### Added
* Config switches to turn parts of the mod off, for modpacks (section `[features]` of
  `config/hammersenchantments-server.toml`):
  * each of the 44 enchantments, one by one. A disabled enchantment can no longer be obtained (enchanting table,
    villagers, loot, mob equipment, Ascension Tomes), is hidden from the creative menu and JEI, and has no effect.
    Items that already have it keep it (nothing is deleted from the world) and it works again if turned back on;
  * the Ascension Tome (`ascensionTome`): no more tomes in loot, and existing tomes can no longer be used.
* New startup config `config/hammersenchantments-startup.toml`: `hammers = false` removes every hammer and core
  recipe (and their recipe advancements) and hides them, for packs that only want the enchantments.
* Russian translation. The Simplified Chinese, Brazilian Portuguese and Ukrainian translations now cover the whole
  mod (enchantments, descriptions, Ascension Tome); the Ukrainian "Impact" hammers and cores got a clearer name.
  Corrections from native speakers are welcome.

## [1.0.2] for Minecraft 1.21.1 – 2026-12-03

### Changed
* Ported to Minecraft 1.21.1 (NeoForge 21.1, Java 21). Same features, balance and texts as 1.0.2 for 26.3,
  except for these differences forced by 1.21.1:
  * Sifting: no copper nugget in the bonus loot (copper nuggets do not exist in 1.21.1).
  * Vampirism: shown in the enchanting table for swords only (spears do not exist in 1.21.1). Axes can still get
    it from books, like on 26.3.
  * Undertow: "in water" checks the water at the target's feet (1.21.1 has no "is in water" check for this).
  * Gameplay config file: `config/hammersenchantments-server.toml` (can be overridden per world in
    `<world>/serverconfig/`; still decided by the server and sent to players).

## [1.0.2] – 2026-12-02

### Added
* Key to turn Auto Smelt on/off for yourself (N by default, Options > Controls > Hammers & Enchantments).
  The setting is saved per player.

### Changed
* Auto Smelt: no more flame particles.
* Auto Smelt: the furnace XP is now only given for ores (vanilla and modded). Smelting other blocks
  (cobblestone, sand, logs...) still works but gives no XP.

## [1.0.1] – 2026-12-02

### Added
* Optional JEI integration: each Ascension Tome is shown separately in the item list, one per enchantment
  (EMI will follow once EMI exists for Minecraft 26.x).

## [1.0.0] – 2026-12-02

### Changed (fork of Just Hammers)
* Renamed the mod to **Hammers & Enchantments** (mod id `hammersenchantments`, package
  `io.github.lucasaw2.hammersenchantments`).
* NeoForge only: removed the Fabric and common sub-projects, single Gradle project based on the NeoForge 26.3 MDK
  (NeoForge 26.3.0.119, ModDevGradle 2.0.149, Java 25).
* Removed the dependency on **Nanite Library**: registries, config and creative tab now use NeoForge APIs directly
  (`DeferredRegister`, `ModConfigSpec`). One single jar to install.
* Gameplay config is now a NeoForge SYNCED config (`<world>/serverconfig/hammersenchantments-synced.toml`, decided by
  the server and sent to players); client config is `hammersenchantments-client.toml`.

### Changed – hammer mining engine (rewritten)
* Every extra block is now broken through the exact same server code as a block mined by hand
  (`ServerPlayerGameMode#destroyBlock`). As a result, for **each** block of the area:
  * XP is dropped like vanilla, including enchantment modifiers. **Fixed:** Silk Touch hammers no longer give ore XP.
  * Fortune, Silk Touch, Unbreaking and every vanilla / modded enchantment apply.
  * Break events, block protection mods, statistics and hunger work exactly like vanilla.
* New **safety rule** (config `hardnessSafety`, on by default): blocks much harder than the targeted block are not broken
  around it (aiming at stone keeps the obsidian next to it; aiming at obsidian still mines all the obsidian).
* The block outline preview uses the same rules as the server, so it always shows exactly what will break.
* Particles are shown for every broken block of the area.
* The durability tooltip now shows the remaining durability instead of the damage taken.
* New tooltip line: sneak to mine a single block.

### Added
* 44 new enchantments (data-driven JSON + Java effects), see `docs/ENCHANTMENTS.md`. Hammers accept them like pickaxes.
* Hammer-only enchantments: Crushing, Disposal, Selective.
* Ascension Tome: rare loot item raising one enchantment above its maximum in an anvil (max 2 per item).
* Fortune and Looting give +15 % XP per level (configurable).
* Enchantment descriptions on enchanted books (compatible with Enchantment Descriptions).
* Translations: English, French, Italian, Spanish, German.
* New logo and banner.
* Automated tests: 58 GameTests (`runGameTestServer`) and a self-playing client test (`runClientAutoTest`).

---

# Original Just Hammers changelog


## [26.3.0.1]

### Changed
* Ported to Minecraft 26.3
* JustHammers now requires Nanite Library as a dependency. This is a library that provides common functionality for Nanite mods.

## [26.2.0.1]

### Changed
* Ported to Minecraft 26.2

## [26.1.2.1]

### Changed
* Updated to NeoForge `26.1.2.21-beta` to resolve a breaking change

## [26.1.0.1]

### Changed

- Ported to 26.1+

## [21.11.1]

### Added

- Add `PT_br` Localization thanks to @PrincessStellar

## [21.10.0]

### Changed

- Updated to Minecraft 1.21.9/10

## [21.8.3]

### Fixed

- Switch to using shift check instead of crouching for preventing the hammer from doing it's AOE effect. This means creative flight will now work with holding shift.

## [21.8.2]

### Fixed

- 1.21.8 version of the mod missing recipes

## [21.8.1]

### Changed

- The mod no longer requires architectury as a dependency.
- Minor updates to the toolchain to allow for this move.

### Fixed

- We now fire platform specific events for block break to allow block protection mods to function correctly
- Fluid / Waterlogged blocks will no longer be broken when within range of the hammer

## [21.8.0]

### Changed

- Updated to Minecraft 1.21.8 (And `1.21.7`, `1.21.6`)

## [21.5.1]

### Added

- `zh-cn` translations thanks to [shenyx110](https://github.com/shenyx110) [#65](https://github.com/nanite/JustHammers/issues/65)
- `ja_jp` translations thanks to [PExPE3](https://github.com/PExPE3) [#72](https://github.com/nanite/JustHammers/pull/72)

### Fixed

- Blocks not being counted towards the blocks mined statistic [#67](https://github.com/nanite/JustHammers/issues/67)
- Animation resetting on fabric with mending causing the hammer to be delayed in breaking blocks [#64](https://github.com/nanite/JustHammers/issues/64)
- Server issue with BreakBlockEvent [#75](https://github.com/nanite/JustHammers/issues/75)

## [21.4.1]

### Added

- Added a config to disable the no-breaking checks. This means, when enabled, hammers can break in the players inventory when their damage is depleted.
- Added a config option to disable the "fancy" durability in the tooltip as some other mods will already provide something similar.

### Fixed

- XP not dropping for ores and other blocks that drop XP
- Sound being played for all breaking blocks which caused sound engine issues
- Make netherite hammers fire resistant
