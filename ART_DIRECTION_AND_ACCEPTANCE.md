# AETHERIUM equipment visual standard

This is the visual acceptance standard for every wearable armor set and every item in the Genesis 2 forge. The goal is a distinctive, premium fantasy-MMO presentation rather than generic recolors.

## Scope tracked from the source catalog

- 250 registered forge entries: weapons, shields, fans, talismans and other catalogued equipment.
- 20 armor pieces across five sets: Trono Celestial, Emperador Dragon, Abismo Eterno, Guardian de Jade and Coloso Ancestral.
- Genesis 2 remains private and is the source of truth. This client repository imports its generated models and textures at build time using the repository Actions secret `GENESIS2_READ_TOKEN` with read-only access.

## Visual quality rules

### Armor worn on the player
- Build separate head, torso, left/right arm and left/right leg geometry, fitted to the Minecraft player skeleton.
- Add layered plates, raised trims, articulated joints, pauldrons, gauntlets, greaves, boots, helmet crests, capes or cloth pieces only where they suit the set.
- Keep silhouette readable from front, back and side; avoid floating intersections and clipping during walking, crouching, swimming and riding.
- Use set-specific materials and motifs, not one shared silhouette with recolored pixels.
- Add controlled emissive runes/gems and subtle animation only where the lore supports it.

### Every forge item
- Preserve a unique silhouette and recognizable identity for each catalog ID.
- Use the right construction language per archetype: blade bevels and guards; spear sockets and counterweights; axe heads and haft fittings; hammer faces; bow limbs and string; crossbow rails and mechanisms; fan ribs and fabric; talisman paper/jade/cord; shield rims, bosses and straps; scythe sockets and curved blades.
- Create distinct front, back and edge detail; material response must distinguish steel, gold, jade, bone, wood, leather, cloth, crystal and obsidian.
- Add wear, engraving, inlays, rivets, seams and edge highlights deliberately; no noisy over-decoration.
- Item models must remain readable in GUI, ground, first-person and third-person transforms.

## Technical acceptance gates

1. Catalog completeness: exactly all current Genesis 2 forge IDs and all armor IDs are bundled; missing assets fail CI.
2. Geometry: every model parses, has valid bounds/faces/UVs and non-empty geometry.
3. Textures: transparent PNGs have valid dimensions and non-empty alpha; high-resolution upgrades must keep mipmap-safe edges.
4. Armor fit: verify all six body regions on both standard and slim player arms; test movement poses and no body clipping.
5. Item presentation: verify inventory, dropped item, first-person and third-person views for each archetype; inspect each unique item, not just one representative.
6. Performance: cache baked models, avoid per-frame allocations and keep emissive effects lightweight.
7. Compatibility: optional client-only Fabric mod for Minecraft 1.21.4 / Java 21; Paper server requires no client mod to remain playable.

## Release honesty

The current bootstrap release bundles source-generated Genesis 2 item geometry and textures into the mod JAR. That is asset integration, not proof that custom worn-armor rendering or a bespoke high-detail model for every item is complete. Mark a gate complete only after CI validation and in-game visual verification. The existing 32x32 catalog textures and procedural archetype geometry are a starting point; the premium-detail pass must progressively replace generic forms with item-specific sculpted geometry and higher-resolution hand-authored textures.
