# CurseForge project page

Everything to paste when creating the project on https://authors.curseforge.com (Create Project -> Mods).

## Name
Hammers & Enchantments

## Summary (max 250 characters)
3x3 to 5x5x5 hammers where every block counts (XP, Fortune, Silk Touch...) + 48 hand-made vanilla+ enchantments: Vein Miner that finds modded ores, Auto Smelt with furnace XP, Magnetism, Last Stand... and the rare Ascension Tome.

## Categories
Main: **Armor, Tools, and Weapons** — also: **Magic**, **Miscellaneous** (enchantments), **Utility & QoL**

## Logo
`src/main/resources/logo.png` (512x512)

## Images (Images tab)
- `docs/banner.png` (also used at the top of the description)
- `docs/screenshots/hammer_outline.png` – the 5x5 outline preview
- `docs/screenshots/hammer_mining.png` – 5x5 mining, obsidian kept by the safety rule, drops and XP
- `docs/screenshots/creative_tab_en.png` / `creative_tab_fr.png` – creative tab and Ascension Tome tooltip
- `docs/screenshots/book_*.png` – English descriptions on enchanted books (Vein Miner, Auto Smelt, Magnetism, Lumberjack, Last Stand, Wall Grip, Crushing, Endurance, Vampirism)
- `docs/screenshots/book_description_fr.png` / `creative_tab_fr.png` – French versions (optional)
- `docs/screenshots/nightwalker_off.png` + `nightwalker_on.png` – Nightwalker in a dark room

## Licence
GNU General Public License v3.0 (GPL-3.0) — required because the hammers are a fork of Just Hammers.

## Source / Issues links
- Source: https://github.com/Lucasaw2/HammersEnchantments
- Issues: https://github.com/Lucasaw2/HammersEnchantments/issues

## Relations (Relations tab)
- Required: Fabric API, Forge Config API Port
- Optional: Enchantment Descriptions (descriptions are compatible), JEI/EMI (recipes)

## File upload
- File: `build/libs/hammers-enchantments-fabric-<version>+mc26.4.jar` (not the `-sources` one)
- Display name: `Hammers & Enchantments <version> FABRIC (26.4)`
- Release type: Release (or Beta for the first version)
- Game version: 26.4 — Mod loader: Fabric — Java 25 — Environment: Client & Server
- Changelog: copy the Fabric section of that version in `CHANGELOG.md`

---

## Description (paste in the description editor, Markdown mode)

> The ready-to-paste version, with screenshots included, is in `docs/curseforge-description.md`.

![Hammers & Enchantments](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/banner.png)

**Hammers & Enchantments** brings two things to vanilla+ survival (and especially hardcore):

### ⛏️ Hammers that respect your enchantments
Mine **3x3, 3x3x3, 5x5, 5x5x3 or 5x5x5** areas with stone, iron, gold, diamond and netherite hammers.
Unlike most hammer mods, **every block of the area is mined exactly like a block you mine by hand**:

- **XP for every block** (mine 9 coal ores, get 9 times the XP)
- **Fortune, Silk Touch, Unbreaking and every enchantment** apply to each block — vanilla or modded
- Block protection mods, statistics and hunger work as usual
- **Sneak** to mine a single block
- **Safety rule**: aiming at stone won't one-shot the obsidian next to it (aim at the obsidian to mine it)
- Chests and furnaces are never destroyed by the area, and hammers never break (they stop at 1 durability)

Hammer-only enchantments: **Crushing** (cobblestone → gravel → sand), **Disposal** (no more cobblestone spam), **Selective** (only the block you aim at).

### ✨ 48 vanilla+ enchantments
Balanced for hardcore, available in the enchanting table, from villagers and in loot (the strongest ones are treasure only).

| Category | Enchantments |
|---|---|
| Melee | Vampirism, Executioner, Frostbite, Momentum, Reaper, Stagger, Retaliation, Precision |
| Ranged | Hunter's Mark, Ricochet, Longshot, Frostshot, Salvage, Quickdraw, Steady Aim |
| Armour | Last Stand, Second Wind, Molten Skin, Frostguard, Cushioning, Steadfast, Vitality, Recovery, Featherstep, Surefooted, Delicate Touch |
| Tools | Vein Miner, Auto Smelt, Magnetism, Replenish, Excavator, Lumberjack, Bountiful Harvest, Sifting, Endurance |
| Shears | Abundance, Area Shearing, Rainbow, Shepherd's Wisdom |
| Movement | Trailblazer, Wall Grip, Nightwalker, Glider |
| Shield & trident | Counterguard, Undertow |
| Hammers | Crushing, Disposal, Selective |

Highlights:
- **Vein Miner** finds modded ores too (common `#c:ores` tag, ore families, and ore-like block names)
- **Auto Smelt** gives the **furnace XP for ores**, works with **Fortune**, and can be turned off with a key (N by default)
- **Magnetism** pulls items smoothly, like XP orbs
- **Lumberjack** only fells natural trees — your log cabin is safe
- **Last Stand** buys you a few seconds when you're about to die (long cooldown)
- **Recovery** is automatically disabled in hardcore worlds
- **Fortune and Looting** now also give **+15% XP per level**

Full list with exact numbers: [ENCHANTMENTS.md](https://github.com/Lucasaw2/HammersEnchantments/blob/main/docs/ENCHANTMENTS.md)

### 📘 Ascension Tome
A rare tome found in end-game structures (Ancient City, End City, Bastion, Woodland Mansion, Stronghold library).
In an anvil it raises **one** enchantment of your item by one level, **even above the maximum** (Efficiency V → VI).
Max **2 tomes per item**. Protection and single-level enchantments can't be raised. Modded structures can be added in the config.

### 🏆 Advancements
A new **Hammers & Enchantments** tab in the advancements screen (key **L**) with **14 advancements**: from your first hammer to the Netherite Destructor Hammer, breaking **125 blocks in one swing**, mining a whole vein, felling a 64-log tree, being saved by Last Stand, using Ascension Tomes, and collecting **all 48 enchantments**. The hammer advancements disappear when the hammers are turned off.

### ⚙️ Config & datapacks
Everything important is configurable (`config/hammersenchantments-synced.toml`) and most balance is in datapack-editable JSON (enchantments, crushing table, tags).

**Modpack friendly**: every enchantment can be **turned off one by one**, as well as the Ascension Tome — a disabled enchantment can no longer be obtained, is hidden from the creative menu, JEI and EMI, and does nothing. Only want the enchantments? Set `hammers = false` in `config/hammersenchantments-startup.toml` to remove the hammers.

### 🔌 Compatibility
**JEI** (every version) and **EMI** (Minecraft 1.21.1 — EMI does not exist for 26.x yet) show one entry per Ascension Tome. Book descriptions are compatible with **Enchantment Descriptions**.

### 🌍 Languages
English, Français, Italiano, Español, Deutsch, Русский, Українська, Português (Brasil), 简体中文. Descriptions compatible with **Enchantment Descriptions**.

### Credits
- Hammers are a fork of **[Just Hammers](https://www.curseforge.com/minecraft/mc-mods/just-hammers)** by ErrorMikey / Nanite (GPLv3), hammer textures by Rid.
- Licence: **GPL-3.0** — source code on GitHub.

---

## Description en français (si tu veux la mettre en dessous)

**Hammers & Enchantments** ajoute des marteaux qui minent de 3x3 à 5x5x5 où **chaque bloc compte** (XP, Fortune, Toucher de soie et tous les enchantements s'appliquent à chaque bloc), **48 enchantements vanilla+** équilibrés pour le hardcore (Filon qui détecte les minerais moddés, Fonte automatique avec l'XP du four, Magnétisme, Dernier rempart...) et le **Tome d'ascension**, un objet rare qui monte un enchantement au-dessus de son maximum (2 par objet maximum). Un onglet de **14 progrès** (touche L) accompagne le tout. Traduit en français, anglais, italien, espagnol et allemand.

## Future versions (ideas)
- Port to the next Minecraft versions (26.4+) as they come out; versions for older 1.21.x are possible but need backports of the data-driven enchantment format (1.21+ only).
- A Fabric version is possible later (Just Hammers had one), but would need the enchantment effects rewritten for Fabric events.
