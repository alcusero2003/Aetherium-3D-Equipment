# AETHERIUM Weapon Gameplay System

## Goal

The 250 Forge weapons must be different in combat, not only in name, texture or model. A vanilla item is allowed as an internal carrier for inventory compatibility, but it must not define the weapon's final combat identity.

This document defines the integration contract for the optional Fabric client mod and the Paper-side combat implementation. It is a specification, not a claim that server combat mechanics are already implemented.

## Non-negotiable architecture

- Paper is authoritative for damage, cooldowns, stamina, status effects, durability, projectiles, hit detection, crafting and anti-cheat.
- Fabric is optional and client-only: it supplies custom models, animations, particles, sound presentation, HUD/tooltip presentation and visual feedback.
- Genesis 1 and Genesis 2 remain private. The client repository must not publish imported private assets.
- The stable weapon identity is a machine-readable ID, never a translated display name or lore line.
- The vanilla base material is only a carrier. Server code must resolve the AETHERIUM profile before applying combat behavior.
- Ordinary vanilla weapons must retain vanilla behavior when they do not carry an AETHERIUM marker.

## Stable item identity

Every crafted or granted weapon must carry:

- aetherium:weapon_id: namespaced stable ID, e.g. forja/katana_de_la_tormenta_roja.
- aetherium:weapon_schema: integer schema version.
- aetherium:weapon_instance: unique instance UUID for ownership, persistence and anti-duplication.
- Optional rolled values (affixes, upgrade level, binding) stored separately from the base profile.

The Paper provider should store these values in PersistentDataContainer and ensure the identity is serialized into the item data visible to the client. The exact Paper-to-client serialization adapter must be verified against the current item provider before the client attempts to read it. Do not guess a marker format.

## Combat profile fields

Each of the 250 catalog IDs receives an explicit server-side profile. Profiles should support:

| Field | Meaning |
|---|---|
| archetype | sword, dagger, spear, axe, hammer, bow, crossbow, staff, scythe, fan or shuriken |
| role | duelist, assassin, vanguard, breaker, marksman, caster, controller or hybrid |
| damage | base weapon damage, not a vanilla material default |
| attack_speed | attacks per second or a clearly defined cooldown |
| reach | validated melee reach; do not silently extend hitboxes client-side |
| poise | resistance to interruption while attacking |
| stagger | impact pressure against enemies |
| stamina_cost | server-side cost per attack or ability |
| critical_chance / critical_multiplier | bounded critical system |
| armor_pierce | bounded mitigation bypass |
| durability_profile | wear per hit, block or ability |
| ability_id | one or more server-registered abilities |
| ability_cooldown | server-authoritative cooldown |
| skill_tags | Skill-Forge class/evolution compatibility |
| rarity / tier | progression and crafting tier |

Do not derive final combat power from rarity alone. A rare fast dagger should not simply have the same damage as a slow colossal hammer with a larger number.

## Archetype combat identities

| Family | Intended combat identity | Distinct mechanics |
|---|---|---|
| Sword / katana / greatsword | adaptable melee or committed heavy cuts | combo chains, parry windows, stance finishers |
| Dagger / twin blades | mobility and precision | backstab window, quick combo, bleed or marked target |
| Spear / trident / halberd | spacing and control | thrust, brace, sweep, anti-charge |
| Axe | armor and guard pressure | cleave, guard break, wound |
| Hammer / maul | slow impact and poise break | charged strike, knockback, stagger |
| Bow | precision ranged | draw strength, aimed shot, elemental arrow profile |
| Crossbow | prepared burst | reload timing, piercing bolt, siege bolt |
| Staff / scepter / wand | spell channel and resource use | projectile, ward, elemental channel |
| Scythe | area control and harvest arcs | wide sweep, pull/mark, execute threshold |
| Fan | mobile control / support | gust, deflect, short-range cone |
| Shuriken | fast ranged utility | multi-throw, ricochet or mark |

These are role families, not a restriction that every weapon in one family must behave identically. Individual profiles select their own ability and tuning.

## Individual identity and progression

Every catalog ID must have an explicit profile entry. Profiles may share a role template, but no two items should be made identical just by changing the title. Distinguish them through a deliberate combination of:

1. Primary combat role and stat curve.
2. One signature active ability or a clearly documented passive.
3. A secondary trait or elemental/status interaction.
4. Skill-Forge tags and compatible evolutions.
5. Crafting tier, materials and upgrade path.

Example design targets (illustrative, not final balance values):

- Katana de la Tormenta Roja: fast duelist; short combo chain; charged finisher applies a brief storm mark.
- Martillo de los Titanes: very slow breaker; high stagger/poise pressure; charged ground impact with a long cooldown.
- Tridente de Nereida: spacing controller; thrust and return/pull interaction; stronger in water if the server profile explicitly enables it.
- Daga Veneno Esmeralda: assassin; short reach and low raw impact; poison buildup only when its server-side proc succeeds.
- Arco Cazador de Dracos: precision marksman; bonus against configured large-creature tags, not a hard-coded bonus against every entity.

## Crafting and carrier-item behavior

The Astral Forge recipe must create the marked AETHERIUM item, not merely a vanilla sword with a custom name/model. Recipe validation must check:

- Correct output stable ID and schema version.
- Required materials and progression unlocks.
- No duplicate or missing output marker.
- No loss of identity when the item is moved, stored, repaired, upgraded or traded.
- Recrafting and repair rules do not duplicate instance UUIDs or roll values.
- The carrier material is selected for inventory/use compatibility only; combat stats are always read from the AETHERIUM profile.

Different carrier materials may be used by archetype when useful for vanilla interaction compatibility, but this must never become the source of weapon damage or ability behavior.

## Paper-side event pipeline

1. Resolve the held stack's stable AETHERIUM ID.
2. If no valid ID exists, allow normal vanilla behavior.
3. Load the immutable weapon profile and instance data.
4. Validate player state, cooldown, stamina, class restrictions and target rules.
5. Apply server-authoritative hit/damage/knockback/status logic.
6. Persist durability, cooldown and instance progression.
7. Send a compact visual event to clients when an enhanced animation, projectile or effect is appropriate.

All abilities must have server-side cooldowns, permission checks, target validation and rate limits. Client packets may request an action but must never decide whether it hits or how much damage it deals.

## Client mod responsibilities

- Resolve the same stable ID to the custom item model and texture.
- Keep first-person, third-person, GUI and dropped-item transforms consistent.
- Add weapon-specific swing/charge/idle presentation only where the server sends or authorizes the relevant state.
- Present profile stats and ability descriptions only when the item identity can be read reliably.
- Fall back cleanly to the normal item renderer when an ID is absent or unknown.
- Never alter actual damage, cooldown, reach, projectile hit results or server inventory state.

## Validation gates

- All 250 forge IDs have exactly one profile; no missing or duplicate IDs.
- Every profile references a known archetype, role, ability and Skill-Forge tag.
- All numeric fields are finite and inside configured balance bounds.
- Recipe outputs preserve the stable ID and unique instance data.
- Vanilla items without the marker remain unaffected.
- Combat tests cover PvE, PvP, shields, armor, cooldowns, reconnects, death drops, storage, trading and upgrades.
- Test both with and without the optional Fabric client mod.
- Do not mark the system complete until the Paper integration and live server tests pass.

## Current implementation status

The client project currently has a catalog reader and stable-ID index and compiles on Java 21. This document defines the next server/client integration work. It does not mean the 250 combat profiles, Paper combat engine, custom animations or worn armor renderer are already implemented.
