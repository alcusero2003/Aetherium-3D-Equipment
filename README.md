# Aetherium 3D Equipment

Optional client-side Fabric mod for AETHERIUM — Minecraft 1.21.4, Java 21.

## Scope

- Custom 3D worn armor for the five Genesis 2 sets (20 pieces).
- Custom 3D held-item presentation for all 250 registered Genesis 2 forge entries, including weapons, shields, fans, talismans and other catalogued equipment.
- Distinct silhouettes and construction details per item archetype; no single recolored generic model.
- Client-only rendering. Paper servers remain playable without this mod; enhanced visuals require it on the client.
- Preserve the server's existing item IDs and Genesis 2 resource-pack compatibility.

## Source access for CI

Genesis 2 remains private. The build workflow checks it out using a read-only GitHub Actions secret:

1. Create a fine-grained personal access token under the `alcusero2003` account.
2. Grant access only to `Aetherium-Genesis-2` with **Contents: Read-only**.
3. Add it to this repository under **Settings → Secrets and variables → Actions** as `GENESIS2_READ_TOKEN`.
4. Never commit the token or paste it into source files.

Public visitors can clone and build the client repository, but reproducing the asset-import step requires authorized read access to the private Genesis 2 source.

## Equipment inspection UI

See [AETHERIUM_INSPECTION_TOOLTIP.md](AETHERIUM_INSPECTION_TOOLTIP.md) for the premium hover-inspection panel, [PAPER_ITEM_METADATA_CONTRACT.md](PAPER_ITEM_METADATA_CONTRACT.md) for the stable Paper item marker and optional display fields. The client now contains the inventory/container hover renderer; live display requires the Paper item provider to write the documented marker.

## Weapon gameplay

See [WEAPON_GAMEPLAY_SYSTEM.md](WEAPON_GAMEPLAY_SYSTEM.md) for the 250-weapon combat identity and Paper/Fabric integration contract.

## Build

Requires JDK 21 and Gradle 8.12+.

```bash
gradle build
```

The distributable JAR is generated in `build/libs/`.

## Release honesty

A successful Java compilation does not by itself prove that every model has premium detail or that worn armor fits every player pose. Each stage must pass asset validation and in-game visual checks before being marked complete.
