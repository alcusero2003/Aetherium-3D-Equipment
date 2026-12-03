package net.aetherium.equipment;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the explicit AETHERIUM marker and optional inspection fields from
 * minecraft:custom_data. It deliberately never identifies items by name,
 * lore or vanilla carrier material.
 */
public final class EquipmentMetadata {
    private static final String[] ID_KEYS = {
            "aetherium:equipment_id", "aetherium:weapon_id", "aetherium:armor_id",
            "equipment_id", "weapon_id", "armor_id"
    };

    private EquipmentMetadata() {
    }

    public record View(String displayName, String rarity, String level,
                       Map<String, String> stats, List<String> abilities,
                       String provenance) {
        public View {
            stats = Map.copyOf(stats);
            abilities = List.copyOf(abilities);
        }
    }

    public record Resolved(EquipmentCatalog.Entry entry, View view) {
    }

    public static Optional<Resolved> resolve(ItemStack stack, EquipmentCatalog.Snapshot catalog) {
        if (stack == null || stack.isEmpty() || catalog == null) return Optional.empty();
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null || component.isEmpty()) return Optional.empty();

        NbtCompound root = component.getNbt();
        String stableId = findId(root);
        if (stableId.isBlank()) return Optional.empty();

        Optional<EquipmentCatalog.Entry> found = catalog.find(stableId);
        if (found.isEmpty() && !stableId.contains("/")) {
            found = catalog.findForge(stableId);
            if (found.isEmpty()) found = catalog.findArmor(stableId);
        }
        if (found.isEmpty()) return Optional.empty();

        NbtCompound data = findDataCompound(root);
        return Optional.of(new Resolved(found.get(), readView(data)));
    }

    private static String findId(NbtCompound root) {
        for (String key : ID_KEYS) {
            String value = root.getString(key);
            if (!value.isBlank()) return value;
        }
        for (String containerKey : new String[]{"aetherium", "PublicBukkitValues", "public_bukkit_values"}) {
            NbtCompound nested = root.getCompound(containerKey);
            for (String key : ID_KEYS) {
                String value = nested.getString(key);
                if (!value.isBlank()) return value;
            }
        }
        return "";
    }

    private static NbtCompound findDataCompound(NbtCompound root) {
        NbtCompound nested = root.getCompound("aetherium");
        return nested.isEmpty() ? root : nested;
    }

    private static View readView(NbtCompound data) {
        String displayName = first(data, "display_name", "name");
        String rarity = first(data, "rarity", "tier");
        String level = first(data, "level", "item_level");

        Map<String, String> stats = new LinkedHashMap<>();
        addNumber(stats, data, "damage", "Daño");
        addNumber(stats, data, "attack_speed", "Velocidad");
        addNumber(stats, data, "armor", "Armadura");
        addNumber(stats, data, "toughness", "Dureza");
        addNumber(stats, data, "knockback_resistance", "Resistencia al empuje");
        addNumber(stats, data, "reach", "Alcance");
        addNumber(stats, data, "poise", "Firmeza");
        addNumber(stats, data, "stagger", "Aturdimiento");
        addNumber(stats, data, "critical_chance", "Prob. crítica");
        addNumber(stats, data, "armor_pierce", "Penetración");

        List<String> abilities = new ArrayList<>();
        String ability = first(data, "ability_name", "ability");
        String passive = first(data, "passive_name", "passive");
        if (!ability.isBlank()) abilities.add(ability);
        if (!passive.isBlank()) abilities.add(passive);

        String provenance = first(data, "provenance", "source_event", "crafted_by");
        return new View(displayName, rarity, level, stats, abilities, provenance);
    }

    private static String first(NbtCompound data, String... keys) {
        for (String key : keys) {
            String value = data.getString(key);
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static void addNumber(Map<String, String> target, NbtCompound data,
                                  String key, String label) {
        if (!data.contains(key, 99)) return;
        double value = data.getDouble(key);
        if (!Double.isFinite(value)) return;
        String formatted = Math.abs(value - Math.rint(value)) < 0.0001
                ? Long.toString(Math.round(value))
                : String.format(java.util.Locale.ROOT, "%.2f", value);
        target.put(label, formatted);
    }
}
