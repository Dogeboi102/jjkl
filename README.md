# Domain Expansion: Malevolent Shrine
### An Iron's Spells 'n Spellbooks Addon

> *"Domain Expansion: Malevolent Shrine."*
> — Ryomen Sukuna, Jujutsu Kaisen

---

## Overview

This addon adds **Domain Expansion: Malevolent Shrine** from *Jujutsu Kaisen* as a **Legendary**
spell to Iron's Spells 'n Spellbooks, using the **Ender school** (cursed energy / void aesthetic).

---

## Spell Details

| Property | Value |
|---|---|
| School | Ender (Cursed Energy) |
| Rarity | Legendary |
| Cast Type | Long (3-second wind-up) |
| Cooldown | 120 seconds |
| Max Level | 5 |
| Mana Cost | Very high (×3 multiplier) |

### Mechanics

- **Cleave** — Massive AoE damage to all entities within the domain (16–24 block radius, scales with level). Damage falls off slightly with distance.
- **Dismantle** — A second independent magic damage burst hits every target (50% of Cleave). This represents Dismantle's "precise cut" nature — it bypasses the falloff.
- **Domain Debuffs** — All caught entities receive **Slowness III** and **Weakness II** for 10 seconds (trapped in the shrine).
- **Knockback** — Targets are blown outward from the caster (the slash visual).
- **Environmental Destruction** *(Level 3+)* — Fragile blocks (glass, leaves, grass, etc.) within ~8 blocks are destroyed, representing the shrine's "no barriers" property.
- **Domain Boundary** — 12 lightning strikes ring the perimeter as a visual boundary.

### Damage Per Level (base, before spell power)

| Level | Cleave | Dismantle | Total |
|---|---|---|---|
| 1 | 12 | 6 | 18 |
| 2 | 18 | 9 | 27 |
| 3 | 24 | 12 | 36 |
| 4 | 30 | 15 | 45 |
| 5 | 36 | 18 | 54 |

*(All values further multiplied by your Ender spell power.)*

---

## Setup

### Requirements

- Minecraft **1.21.1**
- **NeoForge** 21.1.172+
- **Iron's Spells 'n Spellbooks** 3.15.x
- **Curios API** (required by ISS)
- Java 21

### Building

```bash
./gradlew build
```

The output jar will be in `build/libs/`.

### Installing

Drop the compiled `.jar` into your `mods/` folder alongside Iron's Spells 'n Spellbooks.

---

## Obtaining the Spell In-Game

Because it is Legendary rarity, it will not appear in common loot. Options:

1. **Dungeon/Stronghold/End City loot** — ISS populates these automatically for legendary spells.
2. **Command**: `/ironsSpellbooks give_spell malevolent_shrine:malevolent_shrine 5`
3. **Creative Mode**: Find it in the ISS spell scroll creative tab.

---

## Customization

You can override the spell's config (cooldown, mana, damage, etc.) by placing a JSON file at:

```
config/irons_spellbooks/spells/malevolent_shrine/malevolent_shrine.json
```

Run `/ironsSpellbooks config generate_file malevolent_shrine:malevolent_shrine full` in-game to generate a template.

---

## Structure

```
src/main/java/com/jjkaddon/malevolentshrine/
├── MalevolentShrineAddon.java          # @Mod entrypoint
├── registry/
│   └── SpellRegistry.java              # DeferredRegister for spells
└── spells/
    └── MalevolentShrineSpell.java      # Core spell logic

src/main/resources/
├── META-INF/neoforge.mods.toml
├── assets/malevolent_shrine/
│   ├── lang/en_us.json
│   └── textures/spell_icons/
│       └── malevolent_shrine.png       # 64×64 spell icon
└── data/malevolent_shrine/
    └── spells/
        └── malevolent_shrine.json      # Default config values
```

---

## License

MIT — feel free to use, modify, and redistribute. Attribution appreciated.
