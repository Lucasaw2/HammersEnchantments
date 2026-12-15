![Hammers & Enchantments](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/banner.png)

**Hammers & Enchantments** brings two things to vanilla+ survival (and especially hardcore): hammers where every block counts, and 48 hand-made enchantments.

### 📦 Versions
| Loader | Minecraft | Also needs |
|---|---|---|
| **NeoForge** | 1.21.1, 26.1.2, 26.2, 26.3, 26.4 (beta) | — |
| **Fabric** | 1.21.1, 26.2, 26.3, 26.4 | **Fabric API**, **Forge Config API Port** |

Same features, balance and translations on every version.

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

**Crafting** — all in the crafting table; JEI, EMI and the recipe book show every recipe:

| Hammer | Area | Ingredients |
|---|---|---|
| Hammer | 3x3 | 3 smooth stone (not cobblestone), iron ingots, gold ingots, diamonds or netherite ingots + 3 sticks |
| Impact Hammer | 3x3x3 | 3 blocks of the material (smooth stone for stone) + **Impact Core** + 2 sticks |
| Reinforced Hammer | 5x5 | 3 blocks + **Reinforced Core** + 2 sticks |
| Reinforced Impact Hammer | 5x5x3 | 3 blocks + **Reinforced Impact Core** + 2 sticks |
| Destructor Hammer | 5x5x5 | 3 blocks + **Destruction Core** + 2 sticks |

<details>
<summary>📷 Hammer recipes (pictures)</summary>

**Stone Hammer** (smooth stone, not cobblestone — iron, gold, diamond and netherite work the same way)

![Stone Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/stone_hammer.png)

**Iron Hammer**

![Iron Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/iron_hammer.png)

**Iron Impact Hammer** (3x3x3)

![Iron Impact Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/iron_impact_hammer.png)

**Iron Reinforced Hammer** (5x5)

![Iron Reinforced Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/iron_reinforced_hammer.png)

**Iron Reinforced Impact Hammer** (5x5x3)

![Iron Reinforced Impact Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/iron_reinforced_impact_hammer.png)

**Iron Destructor Hammer** (5x5x5)

![Iron Destructor Hammer recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/iron_destructor_hammer.png)

</details>

The cores are made one from another:
- **Impact Core**: Netherite Hammer + iron block + gold block + 6 redstone dust
- **Reinforced Core**: Impact Core + 2 gold blocks + 6 redstone blocks
- **Reinforced Impact Core**: Reinforced Core + diamond block + gold block + 6 redstone blocks
- **Destruction Core**: Reinforced Impact Core + 2 diamond blocks + 6 redstone blocks

<details>
<summary>📷 Core recipes (pictures)</summary>

**Impact Core**

![Impact Core recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/impact_core.png)

**Reinforced Core**

![Reinforced Core recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/reinforced_core.png)

**Reinforced Impact Core**

![Reinforced Impact Core recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/reinforced_impact_core.png)

**Destruction Core**

![Destruction Core recipe](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/recipes/destruction_core.png)

</details>

![Destructor Hammer mining 5x5x5](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/gifs/hammer.gif)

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

**Vein Miner**: sneak and mine one ore, the whole vein comes out (other veins stay):

![Vein Miner](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/gifs/vein_miner.gif)

**Lumberjack**: sneak and chop one log, the whole tree falls:

![Lumberjack](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/gifs/lumberjack.gif)

Every enchanted book shows a short description (compatible with *Enchantment Descriptions*):

![Auto Smelt description](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/screenshots/book_auto_smelt.png)

Full list with exact numbers: [ENCHANTMENTS.md](https://github.com/Lucasaw2/HammersEnchantments/blob/main/docs/ENCHANTMENTS.md)

### 📘 Ascension Tome
A rare tome found in end-game structures (Ancient City, End City, Bastion, Woodland Mansion, Stronghold library).
In an anvil it raises **one** enchantment of your item by one level, **even above the maximum** (Efficiency V → VI).
Max **2 tomes per item**. Protection and single-level enchantments can't be raised. Modded structures can be added in the config.

![Ascension Tomes](https://raw.githubusercontent.com/Lucasaw2/HammersEnchantments/main/docs/screenshots/creative_tab_en.png)

### 🏆 Advancements
A new **Hammers & Enchantments** tab in the advancements screen (key **L**) with **14 advancements**: from your first hammer to the Netherite Destructor Hammer, breaking **125 blocks in one swing**, mining a whole vein, felling a 64-log tree, being saved by Last Stand, using Ascension Tomes, and collecting **all 48 enchantments**. The hammer advancements disappear when the hammers are turned off.

### ⚙️ Config & datapacks
Everything important is configurable (`config/hammersenchantments-synced.toml` — named `hammersenchantments-server.toml` on NeoForge before Minecraft 26.3 and on Fabric before 26.4) and most balance is in datapack-editable JSON (enchantments, crushing table, tags).

**Modpack friendly**: every enchantment can be **turned off one by one**, as well as the Ascension Tome — a disabled enchantment can no longer be obtained, is hidden from the creative menu, JEI and EMI, and does nothing. Only want the enchantments? Set `hammers = false` in `config/hammersenchantments-startup.toml` to remove the hammers.

### 🔌 Compatibility
**JEI** (every version, NeoForge and Fabric) and **EMI** (1.21.1, NeoForge and Fabric — EMI does not exist for 26.x yet) show one entry per Ascension Tome. Book descriptions are compatible with **Enchantment Descriptions**.

### 🌍 Languages
English, Français, Italiano, Español, Deutsch, Русский, Українська, Português (Brasil), 简体中文.

### Credits
- Hammers are a fork of **[Just Hammers](https://www.curseforge.com/minecraft/mc-mods/just-hammers)** by ErrorMikey / Nanite (GPLv3), hammer textures by Rid.
- Licence: **GPL-3.0** — source code on [GitHub](https://github.com/Lucasaw2/HammersEnchantments).
