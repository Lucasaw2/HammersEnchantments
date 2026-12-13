# Modrinth project page

Everything to fill in when creating the project on https://modrinth.com (top right **+** -> **New project**).
Field values are in English (Modrinth requires an English description).

## Étapes (en français)
1. Sur modrinth.com, connecte-toi (un compte GitHub marche), puis **+** -> **New project**.
2. Remplis **Name**, **URL** (slug), **Summary** et **Visibility = Public** (voir plus bas), puis **Create**.
3. Dans **Settings** : icône, **Description** (colle `docs/modrinth-description.md`), **Links**, **License**, **Tags**,
   **Environment**, **Content disclosures**.
4. Dans **Gallery** : ajoute les images de la liste plus bas (la bannière en "Featured").
5. Dans **Versions** : **Create version** pour chaque jar du tableau plus bas (seulement la dernière version, 1.3.0, pas les anciennes).
6. Clique sur **Submit for review**. Un modérateur vérifie la page avant qu'elle soit publique (souvent quelques jours).
7. Optionnel : pour être payé (revenus publicitaires), active la monétisation dans les réglages de ton compte Modrinth.

## Name
Hammers & Enchantments

## URL (slug)
`hammers-enchantments` -> https://modrinth.com/mod/hammers-enchantments (free on 2026-12-11)

## Summary (no formatting, must not repeat the name)
3x3 to 5x5x5 hammers where every block counts (XP, Fortune, Silk Touch) and 48 vanilla+ enchantments: Vein Miner for modded ores, Auto Smelt with furnace XP, Magnetism, Last Stand and the rare Ascension Tome.

## Icon
`src/main/resources/logo.png` (512x512)

## Description
Paste the whole content of `docs/modrinth-description.md` (Markdown). It is the CurseForge description with links to
the Modrinth pages of the dependencies and of Just Hammers.

## Links
- Source code: https://github.com/Lucasaw2/HammersEnchantments
- Issue tracker: https://github.com/Lucasaw2/HammersEnchantments/issues
- Wiki page: https://github.com/Lucasaw2/HammersEnchantments/blob/main/docs/ENCHANTMENTS.md
- Discord: (leave empty)

## License
**GPL-3.0-only** (GNU General Public License v3.0 only) — required because the hammers are a fork of Just Hammers.
License URL: https://github.com/Lucasaw2/HammersEnchantments/blob/main/LICENSE

## Tags
- Categories: **Equipment**, **Magic**, **Game Mechanics**, **Utility**
- Featured (shown on the search card, max 3): **Equipment**, **Magic**, **Game Mechanics**

## Environment
**Client and server — required on both** (the mod adds items, enchantments and advancements).
On the older form: Client side = Required, Server side = Required.

## Content disclosures
- **Contains AI-generated content: yes.** The code and the translations were written with AI help; Modrinth's rules
  ask for this box whenever AI output is a large part of the code, assets or texts. The logo and banner are drawn by
  `tools/DrawLogo.java` from the in-game textures and the gallery only has real in-game captures, so no
  AI-generated images (those are not allowed at all).
- Other disclosures: none (no data sent anywhere, no ads, no client cheats).

## Gallery
| File | Title | Description |
|---|---|---|
| `docs/banner.png` (**Featured**) | Hammers & Enchantments | Hammers where every block counts, 48 enchantments and the Ascension Tome |
| `docs/gifs/hammer.gif` | Destructor Hammer | Mining a 5x5x5 area: every block gives its drops and its XP |
| `docs/gifs/vein_miner.gif` | Vein Miner | Sneak and mine one ore: the whole vein comes out |
| `docs/gifs/lumberjack.gif` | Lumberjack | Sneak and chop one log: the whole tree falls |
| `docs/screenshots/hammer_outline.png` | Area preview | The outline shows the 5x5 area before you mine |
| `docs/screenshots/hammer_mining.png` | Safety rule | Obsidian next to the stone is kept unless you aim at it |
| `docs/screenshots/creative_tab_en.png` | Ascension Tome | Raises one enchantment above its maximum, 2 per item |
| `docs/screenshots/book_auto_smelt.png` | Auto Smelt | Every enchanted book explains what it does |
| `docs/screenshots/book_last_stand.png` | Last Stand | A few seconds of survival when you are about to die |
| `docs/screenshots/nightwalker_on.png` | Nightwalker | A treasure helmet enchantment: dark places look a bit brighter |

## Versions (one "Create version" per jar)
The jars are in `C:\DEV\HammersEnchantments-jars\` (the CI jars of the GitHub release, not `-sources`).

| Jar (in that folder) | Version name | Version number | Channel | Loader | Game version |
|---|---|---|---|---|---|
| `NeoForge\MC 26.4\hammers-enchantments-neoforge-1.3.0+mc26.4.jar` | Hammers & Enchantments 1.3.0 (26.4) | 1.3.0+mc26.4-neoforge | **Beta** | NeoForge | 26.4 |
| `NeoForge\MC 26.3\hammers-enchantments-neoforge-1.3.0+mc26.3.jar` | Hammers & Enchantments 1.3.0 (26.3) | 1.3.0+mc26.3-neoforge | Release | NeoForge | 26.3 |
| `NeoForge\MC 26.2\hammers-enchantments-neoforge-1.3.0+mc26.2.jar` | Hammers & Enchantments 1.3.0 (26.2) | 1.3.0+mc26.2-neoforge | Release | NeoForge | 26.2 |
| `NeoForge\MC 26.1.2\hammers-enchantments-neoforge-1.3.0+mc26.1.2.jar` | Hammers & Enchantments 1.3.0 (26.1.2) | 1.3.0+mc26.1.2-neoforge | Release | NeoForge | 26.1.2 |
| `NeoForge\MC 1.21.1\hammers-enchantments-neoforge-1.3.0+mc1.21.1.jar` | Hammers & Enchantments 1.3.0 (1.21.1) | 1.3.0+mc1.21.1-neoforge | Release | NeoForge | 1.21.1 |
| `Fabric\MC 26.4\hammers-enchantments-fabric-1.3.0+mc26.4.jar` | Hammers & Enchantments 1.3.0 FABRIC (26.4) | 1.3.0+mc26.4-fabric | Release | Fabric | 26.4 |
| `Fabric\MC 26.3\hammers-enchantments-fabric-1.3.0+mc26.3.jar` | Hammers & Enchantments 1.3.0 FABRIC (26.3) | 1.3.0+mc26.3-fabric | Release | Fabric | 26.3 |
| `Fabric\MC 26.2\hammers-enchantments-fabric-1.3.0+mc26.2.jar` | Hammers & Enchantments 1.3.0 FABRIC (26.2) | 1.3.0+mc26.2-fabric | Release | Fabric | 26.2 |
| `Fabric\MC 1.21.1\hammers-enchantments-fabric-1.3.0+mc1.21.1.jar` | Hammers & Enchantments 1.3.0 FABRIC (1.21.1) | 1.3.0+mc1.21.1-fabric | Release | Fabric | 1.21.1 |

NeoForge 26.4 is **Beta** only because NeoForge 26.4 itself is still in beta: switch to Release once it is stable.

### Dependencies (Dependencies section of each version)
- **Fabric versions**: Required = **Fabric API** (`fabric-api`) and **Forge Config API Port** (`forge-config-api-port`).
- **Every version**: Optional = **Just Enough Items (JEI)** (`jei`).
- **1.21.1 versions**: also Optional = **EMI** (`emi`) — EMI does not exist for 26.x.
- **All versions except 26.4**: also Optional = **Enchantment Descriptions** (`enchantment-descriptions`) — it has no
  26.4 version yet (checked 2026-12-11); add it to the 26.4 versions once it does.

### Changelog (same text for every version)
```
Version 1.3.0 adds 4 enchantments for shears (48 enchantments in total): Abundance (more wool), Area Shearing (shears the sheep around), Rainbow (random wool colors) and Shepherd's Wisdom (a little XP per sheep).
Full changelog: https://github.com/Lucasaw2/HammersEnchantments/blob/main/CHANGELOG.md
```
For later versions, copy that version's section of `CHANGELOG.md`.
