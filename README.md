![Hammers & Enchantments](docs/justhammers-header.png)

# Hammers & Enchantments

A **vanilla+** NeoForge mod for Minecraft **26.3** that combines:

1. **Hammers** that mine 3x3, 3x3x3, 5x5, 5x5x3 and 5x5x5 areas – a fork of
   [Just Hammers](https://github.com/nanite/JustHammers) by **ErrorMikey / Nanite**, improved so every broken block
   behaves exactly like a block you mined by hand (XP, Fortune, Silk Touch, every enchantment).
2. **A pack of new enchantments**, written from scratch and balanced for hardcore survival.

> Made for a private hardcore modpack among friends – feedback welcome!

## Hammers

| Tier | Area | Recipe core |
|------|------|-------------|
| Hammer | 3x3x1 | – |
| Impact Hammer | 3x3x3 | Impact Core |
| Reinforced Hammer | 5x5x1 | Reinforced Core |
| Reinforced Impact Hammer | 5x5x3 | Reinforced Impact Core |
| Destructor Hammer | 5x5x5 | Destruction Core |

Available in stone, iron, gold, diamond and netherite. Hold **Shift** to mine a single block.
Hammers never break: they stop at 1 durability and can be repaired with their material in a crafting grid or anvil.

## Enchantments

See [the enchantment list](docs/ENCHANTMENTS.md) (coming soon).

## Building

Requirements: **Java 25** (Gradle downloads it automatically if missing).

```
./gradlew build        # jar in build/libs/
./gradlew runClient    # test client
```

## Credits & licence

- **Just Hammers** – original hammer code by [ErrorMikey](https://github.com/ErrorMikey) /
  [Nanite](https://github.com/nanite), licensed GPLv3. This project is a fork of it.
- **Hammer textures** by [Rid](https://github.com/Ridanisaurus/), from Just Hammers.
- Some enchantment *ideas* were inspired by the public description of *Enchantments Reforged*. No code, text or
  asset from that mod is used: every enchantment here is an original implementation.
- Translations: pt_BR (PrincessStellar), zh_CN (shenyx110), uk_UA – from Just Hammers.

This mod is licensed under the **GNU General Public License v3.0** – see [LICENSE](LICENSE).
Changes compared to Just Hammers are listed in the [CHANGELOG](CHANGELOG.md).
