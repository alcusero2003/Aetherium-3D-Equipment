# Paper → Client Equipment Metadata Contract

This contract is consumed by `EquipmentMetadata` and the custom hover panel.

## Required identity marker

The Paper item provider must write a stable equipment ID into the item's serialized `minecraft:custom_data` component:

- `aetherium:weapon_id` for Forge weapons and shields.
- `aetherium:armor_id` for armor pieces.
- Or the shared `aetherium:equipment_id` key for either category.

The value must exactly match one catalog ID, including its prefix:
- `forja/<stable_item_id>`
- `armaduras/<stable_item_id>`

Do not use the translated item name, lore, carrier material or custom model data number as the identity.

## Optional inspection fields

Place these optional fields in an `aetherium` compound inside the same custom-data payload:

- `display_name` (string)
- `rarity` (string)
- `level` (string or numeric)
- `damage`, `attack_speed`, `armor`, `toughness`, `knockback_resistance`, `reach`, `poise`, `stagger`, `critical_chance`, `armor_pierce` (numeric)
- `ability_name`, `passive_name` (string)
- `provenance` (string)

Paper's PDC serialization can be nested under `PublicBukkitValues`. The client adapter checks direct namespaced keys and common nested containers, but the actual server-produced item must still be inspected to confirm the exact wire representation.

## Example logical payload

```json
{
  "aetherium:weapon_id": "forja/katana_de_la_tormenta_roja",
  "aetherium": {
    "display_name": "Katana de la Tormenta Roja",
    "rarity": "Épica",
    "level": 42,
    "damage": 18.5,
    "attack_speed": 1.8,
    "poise": 7,
    "ability_name": "Corte del Relámpago",
    "passive_name": "Marca tormentosa"
  }
}
```

This is a logical contract example, not a claim that the live Paper provider currently writes these fields.

## Client behavior

- If the stable ID is absent or unknown, keep the vanilla tooltip.
- If the ID is known but optional stats are absent, show only catalog-backed name/category and the item icon.
- Never invent stats, abilities, rarity, seller, price, owner or expiry.
- Paper remains authoritative; client tooltip values are display-only.
