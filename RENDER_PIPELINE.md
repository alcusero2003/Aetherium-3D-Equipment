# Client rendering integration contract

## Stable identity

The client resolves equipment by the catalog IDs, never by translated display names:

- Forge: `forja/<item_id>`
- Wearable armor: `armaduras/<armor_item_id>`

`EquipmentCatalog.Snapshot` exposes indexed lookup methods for both families. IDs must remain stable when display names or translations change.

## Resource locations

For an ID such as `armaduras/armadura_celestial_casco`:

- Model: `assets/aetherium/models/item/armadura_celestial_casco.json`
- Texture: `assets/aetherium/textures/item/armadura_celestial_casco.png`
- Item definition: `assets/aetherium/items/armadura_celestial_casco.json`

Forge entries use the same layout with their forge item ID.

## Rendering stages

1. **Catalog/index:** load and validate every ID, then provide constant-time lookup.
2. **Held and dropped items:** use the resource-pack item model and its first/third-person, GUI and ground transforms. The model must be inspected in-game; JSON geometry passing QA is not a visual sign-off.
3. **Worn armor:** resolve the equipped stack to an armor catalog ID, select a set-specific model, copy the player limb pose, and render the relevant head/body/arm/leg/boot geometry. Standard and slim player arms require separate fit checks.
4. **Effects:** add restrained emissive accents only after base geometry and lighting are correct.

## Server compatibility boundary

The mod is client-only and does not require a Fabric server. A Paper plugin must identify its custom equipment stacks with a stable machine-readable marker that the client can read. Do not infer identity from localized item names or lore. Before enabling worn-armor replacement, confirm the exact marker emitted by the Paper item provider; otherwise ordinary vanilla armor could be incorrectly replaced.

## Weapon gameplay integration

The combat identity and Paper/Fabric boundary are defined in [WEAPON_GAMEPLAY_SYSTEM.md](WEAPON_GAMEPLAY_SYSTEM.md). In short, vanilla base items are carriers only: Paper must resolve a stable AETHERIUM weapon ID and apply the authoritative profile, while this client mod handles presentation. The client must not fabricate damage or cooldown behavior.

## Current state

- Fabric 1.21.4 / Java 21 project compiles.
- Catalog reader and stable-ID lookup index are implemented.
- First-pass hover inspection panel and custom-data metadata adapter are implemented in the client source; the live Paper marker contract still needs verification.
- CI asset validation checks all 250 forge entries and 20 armor pieces after the private Genesis 2 generators run.
- The standalone compile workflow intentionally does not fetch Genesis 2.
- Articulated worn-armor renderer is registered for player renderers. It resolves only `armaduras/` stable IDs and attaches separate head, torso, shoulder, leg and boot meshes to the corresponding animated `PlayerEntityModel` parts.
- `ArticulatedArmorModels` builds five distinct first-pass fitted 3D silhouettes (Trono Celestial, Emperador Dragón, Abismo Eterno, Guardián de Jade and Coloso Ancestral) attached to animated player body parts.
- Each dynasty now has its own generated 64x32 armor atlas: dark forged base, metallic bevels, rivets, edge highlights and a distinct heraldic sigil. `tools/generate_client_armor_textures.py` creates the five atlases plus a legacy fallback during both standalone and full-asset CI builds; the renderer no longer tints the vanilla iron texture.
- The fitted cuboid meshes remain a first-pass prototype, not final high-detail authored meshes. Slim/classic fit, richer per-piece UV layouts, clipping checks, and in-game visual QA remain open.
- The exact marker emitted by the Paper item provider is still unverified; no unmarked vanilla item is replaced.
