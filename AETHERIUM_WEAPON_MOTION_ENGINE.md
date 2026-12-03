# AETHERIUM Weapon Motion Engine

Optional client-only Fabric feature for Minecraft 1.21.4 / Java 21. The first implementation animates explicitly marked AETHERIUM held items in first person during the vanilla attack swing. Unmarked vanilla items are untouched.

## Motion families
- Shuriken / bo-shuriken / throwing star: compact wrist snap, forward release beat and spin accent.
- Katana / sword / blade: diagonal cutting arc and follow-through.
- Dagger / kunai: short thrust.
- Spear / javelin: direct forward thrust.
- Naginata: wider polearm cut.
- Scythe: long sweeping arc.
- Hammer / maul: weighted downward strike.
- Bow / crossbow: restrained draw/release accent.
- Staff: balanced rotation.
- Fan: quick wrist flourish.
- Shield: compact defensive movement.
- Talisman: controlled casting gesture.

Profiles are selected from stable catalog ID, category and title. No translated display-name lookup is used.

## Phases and boundaries
The vanilla swing envelope drives the wind-up/action/follow-through shape. This initial pass is first-person only. Third-person body choreography, custom thrown-shuriken entities, trails, sound cues and per-skill combo chains remain subsequent increments.

This layer only changes client rendering matrices. It does not alter attack timing, hitboxes, damage, reach, projectile physics, cooldowns or server state. Paper remains authoritative.
