# AETHERIUM Inspection Tooltip — UI/UX Specification

## Purpose

Replace the ordinary text-only hover tooltip for recognized AETHERIUM equipment with a premium inspection panel. It must work in player inventories, containers, auction interfaces and Forge menus without changing the server's inventory behavior.

## Visual direction

- Signature identity: AETHERIUM celestial-fantasy, refined and legible at Minecraft GUI scale.
- Panel: dark translucent material surface, restrained metallic frame, thin luminous edge and small ornamental corner details.
- Rarity accents: restrained color coding; color must never be the only way to communicate rarity.
- Theme variants: Celestial (silver/gold), Dragon Dynasty (jade/red-gold), Jade Guardian (jade/silver), Eternal Abyss (obsidian/violet), Ancestral Colossus (bronze/stone).
- No giant anime artwork behind text, no opaque black rectangle, no repetitive purple grid, no text collision.
- Preserve a readable vanilla fallback for items that are not recognized as AETHERIUM equipment.

## Panel layout

1. Header: item name, rarity label, equipment category, item level/tier and optional binding state.
2. Inspection area: item icon enlarged with a subtle frame; later milestone may add a rotating 3D preview where the screen context permits it.
3. Primary stats: compact two-column stat rows with icon, label and value. Armor can show armor, toughness and knockback resistance; weapons can show damage, attack speed, reach class and poise/stagger values; tools show their relevant attributes.
4. Abilities: separate active abilities and passive traits. Show keybind only when configured, cooldown and a concise effect description.
5. Enchantments: list vanilla and AETHERIUM-exclusive enchantments in distinct groups; never silently omit existing lore/enchants.
6. Provenance: seller, price, expiry, event, crafting source, owner/binding and requirements only when those values are actually present.
7. Footer: stable item ID in advanced/debug mode only; schema and source diagnostics must not clutter normal play.

## Placement and responsive behavior

- Anchor near the hovered slot, preferring the side with more free space.
- Clamp the full panel to the visible screen bounds and flip horizontally/vertically when needed.
- Avoid covering the hovered item and avoid overlapping the minimap area where possible.
- Scale text and spacing for GUI scale changes; support narrow screen widths.
- Long names and descriptions wrap or ellipsize safely; the panel must never grow beyond screen height.
- Keep the panel stable while the pointer remains on the same slot; no flicker from per-frame layout changes.

## Data contract

The tooltip renderer consumes a normalized immutable view model. It does not infer item identity from localized names, lore text, or the vanilla carrier material.

Recommended fields:

- stable_id, schema_version, display_name, category, rarity, tier, theme
- icon/model reference and optional preview reference
- primary_stats: typed numeric stat map
- abilities: id, display_name, kind, cooldown, resource_cost, description, optional keybind
- enchantments: id, display_name, level, source (vanilla or AETHERIUM), description
- provenance: seller, price, currency, expiry, source_event, crafted_at, binding, requirements

All optional fields are omitted when absent. The client must not invent seller, price, expiry, owner, ability or stat data.

## Integration and safety

- The server remains authoritative for all values that affect gameplay.
- The Fabric mod is optional and client-only; it renders data supplied by the item and/or a server integration.
- Unknown or malformed item metadata falls back to vanilla tooltip rendering.
- Do not assume how Paper PersistentDataContainer is serialized into Minecraft 1.21.4 item components. Verify the actual item provider and wire-format before implementing stable-ID extraction.
- Never classify an item as AETHERIUM based only on its material, translated name or lore.
- The renderer must preserve all original tooltip content, including custom lore and enchantments, unless an explicitly configured AETHERIUM presentation replaces it without data loss.

## Implementation milestones

1. Verify the actual AETHERIUM item marker and Paper-to-client serialization using a real item produced by the current Forja/provider.
2. Implement a safe metadata adapter and normalized tooltip view model.
3. Implement the custom panel renderer and slot-aware placement in Minecraft 1.21.4.
4. Add category-specific layouts for armor, melee weapons, ranged weapons, magic weapons and utility items.
5. Add theme skins and optional 3D preview after the base panel is stable.
6. Test in inventory, chest, auction, vendor, Forge, narrow GUI scale and screen edges; test unknown vanilla items for unchanged behavior.

## Acceptance criteria

- Recognized AETHERIUM item shows the custom panel; unrelated vanilla items retain vanilla tooltip.
- The hovered slot remains visible and the panel never clips off-screen.
- Every stat/ability/provenance value comes from verified item or server data.
- Full existing lore and enchantments remain available.
- No Fabric server mod is required for visual presentation.
- No false claim of complete integration until tested in the actual 1.21.4 client and on the Paper server.

## Current status

The client currently contains an implemented first-pass inspection panel (`InspectionTooltipRenderer`), a `HandledScreen` hover hook, and an `EquipmentMetadata` adapter that reads explicit stable IDs from `minecraft:custom_data`. The panel supports rarity accents, category labels, stat rows, abilities, provenance, item count and edge-aware placement. The independent Java 21 compile workflow has passed for the current mainline before the latest UI refinement. The full asset-import workflow still cannot check out private Genesis 2 and therefore skips asset generation and packaging. The exact marker emitted by the live Paper item provider remains unverified; the current adapter is a candidate contract, not proof of end-to-end server integration. In-game testing, full lore/enchantment preservation, scrollable overflow, comparison view and 3D preview remain future work.

## Equipped-item comparison (first implementation)

The hover pipeline now attempts a comparison against the matching equipped slot:
- armor IDs containing the generated part names `casco`, `pechera`, `grebas`, or `botas` map to head/chest/legs/feet;
- weapon categories map to the main hand;
- only stats present on both marked AETHERIUM items are compared;
- positive differences are highlighted as improvements and negative differences as reductions;
- vanilla or unmarked equipment is not treated as AETHERIUM and is not compared.

This is a first-pass numeric comparison, not a combat simulator. It cannot infer hidden Paper-side modifiers or class buffs until the server publishes those values through the stable metadata contract. The comparison source is the player's currently equipped stack in the matching slot. 3D turntable preview and custom worn-player armor geometry remain unimplemented and require separate renderer work and in-game visual QA.
