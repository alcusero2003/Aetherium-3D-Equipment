# AETHERIUM Weapon Motion Engine

Optional client-only Fabric feature for Minecraft 1.21.4 / Java 21.

## Motion families
- Shuriken / bo-shuriken / throwing star: compact wrist snap, forward release beat, rotating 3D visual projectile.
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

## Projectile presentation
The shuriken release uses a client-only ShurikenVisualProjectile, rendered through Minecraft's normal item-entity renderer so the baked equipment model is shown in 3D. It spins, travels briefly and removes itself after its visual lifetime. It is not a dropped item: pickup and gravity are disabled, the entity is inserted only into the local ClientWorld with a local negative ID, and it never reaches Paper or causes damage. Paper's real projectile, hit detection, damage and cooldown remain authoritative.

## Phases and boundaries
The vanilla swing envelope drives the wind-up/action/follow-through shape. Weapon-family arm and torso poses are applied in third person. Combo beat timing varies the release accent across consecutive swings. This is still a presentation layer: no attack timing, hitboxes, damage, reach, authoritative projectile physics, cooldowns or server state are changed.
