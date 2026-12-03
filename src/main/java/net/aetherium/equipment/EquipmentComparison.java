package net.aetherium.equipment;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Compares a hovered AETHERIUM item with the player's matching equipped slot. */
public final class EquipmentComparison {
    private EquipmentComparison() {
    }

    public record Row(String label, String candidate, String equipped,
                      String delta, boolean improvement) {
    }

    public record Result(String equippedName, List<Row> rows) {
        public Result {
            rows = List.copyOf(rows);
        }
    }

    public static Result compare(EquipmentCatalog.Entry candidate,
                                 EquipmentMetadata.View candidateView,
                                 PlayerEntity player,
                                 EquipmentCatalog.Snapshot catalog) {
        if (candidate == null || candidateView == null || player == null || catalog == null) return null;
        EquipmentSlot slot = resolveSlot(candidate);
        if (slot == null) return null;
        ItemStack equipped = player.getEquippedStack(slot);
        if (equipped == null || equipped.isEmpty()) return null;

        var resolved = EquipmentMetadata.resolve(equipped, catalog);
        if (resolved.isEmpty()) return null;
        EquipmentMetadata.View current = resolved.get().view();
        if (current.stats().isEmpty() || candidateView.stats().isEmpty()) return null;

        List<Row> rows = new ArrayList<>();
        for (Map.Entry<String, String> stat : candidateView.stats().entrySet()) {
            String oldValue = current.stats().get(stat.getKey());
            if (oldValue == null) continue;
            try {
                double next = Double.parseDouble(stat.getValue());
                double old = Double.parseDouble(oldValue);
                double delta = next - old;
                if (Math.abs(delta) < 0.0001) continue;
                // All currently exposed combat/defence stats are beneficial when higher.
                // If a future stat is a cost (weight, stamina cost), give it a separate rule.
                boolean improvement = delta > 0;
                String signed = (delta > 0 ? "+" : "") + String.format(Locale.ROOT, "%.2f", delta);
                rows.add(new Row(stat.getKey(), stat.getValue(), oldValue, signed, improvement));
            } catch (NumberFormatException ignored) {
                // Ignore non-numeric or localized values instead of guessing.
            }
        }
        if (rows.isEmpty()) return null;
        String name = resolved.get().view().displayName();
        if (name.isBlank()) name = resolved.get().entry().title();
        return new Result(name, rows);
    }

    private static EquipmentSlot resolveSlot(EquipmentCatalog.Entry entry) {
        String id = entry.id().toLowerCase(Locale.ROOT);
        String category = entry.category().toLowerCase(Locale.ROOT);
        if (id.contains("casco") || id.contains("helmet") || id.contains("head")) return EquipmentSlot.HEAD;
        if (id.contains("pechera") || id.contains("chestplate") || id.contains("chest")) return EquipmentSlot.CHEST;
        if (id.contains("grebas") || id.contains("leggings") || id.contains("legs")) return EquipmentSlot.LEGS;
        if (id.contains("botas") || id.contains("boots") || id.contains("feet")) return EquipmentSlot.FEET;
        if (category.contains("armor") || category.contains("armadura")) return null;
        if (category.contains("weapon") || category.contains("arma") || category.contains("melee")
                || category.contains("ranged") || category.contains("magic")) return EquipmentSlot.MAINHAND;
        return null;
    }
}
