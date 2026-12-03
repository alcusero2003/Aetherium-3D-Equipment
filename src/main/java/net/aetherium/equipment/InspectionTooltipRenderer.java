package net.aetherium.equipment;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Premium, responsive hover panel for explicitly marked AETHERIUM equipment. */
public final class InspectionTooltipRenderer {
    private static final int WIDTH = 218;
    private static final int BACKGROUND = 0xF20B0914;
    private static final int INNER = 0xD9161024;
    private static final int GOLD = 0xFFE2C27A;
    private static final int TEXT = 0xFFF0EAF8;
    private static final int MUTED = 0xFFB8AEC9;
    private static final int DIVIDER = 0xFF59466F;

    private InspectionTooltipRenderer() {
    }

    public static void render(DrawContext context, ItemStack stack,
                              EquipmentMetadata.Resolved resolved, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.textRenderer == null) return;

        EquipmentCatalog.Entry entry = resolved.entry();
        EquipmentMetadata.View view = resolved.view();
        String name = view.displayName().isBlank() ? entry.title() : view.displayName();
        String category = categoryName(entry.category());
        List<String> stats = new ArrayList<>();
        for (Map.Entry<String, String> stat : view.stats().entrySet()) {
            stats.add(stat.getKey() + ": " + stat.getValue());
        }

        int height = 54 + stats.size() * 12
                + (view.abilities().isEmpty() ? 0 : 20 + view.abilities().size() * 11)
                + (view.provenance().isBlank() ? 0 : 16);
        height = Math.max(78, Math.min(height, client.getWindow().getScaledHeight() - 12));

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int x = mouseX + 16;
        int y = mouseY + 12;
        if (x + WIDTH > screenW - 6) x = mouseX - WIDTH - 14;
        if (x < 6) x = 6;
        if (y + height > screenH - 6) y = screenH - height - 6;
        if (y < 6) y = 6;

        drawPanel(context, x, y, WIDTH, height);
        int tx = x + 12;
        int ty = y + 9;
        context.fill(x + WIDTH - 35, y + 7, x + WIDTH - 8, y + 34, 0xFF30233D);
        context.fill(x + WIDTH - 35, y + 7, x + WIDTH - 8, y + 8, GOLD);
        context.drawItem(stack, x + WIDTH - 31, y + 11);
        drawText(context, client, trim(name, 23), tx, ty, GOLD);
        ty += 13;
        String subtitle = category + raritySuffix(view.rarity(), view.level());
        drawText(context, client, trim(subtitle, 32), tx, ty, MUTED);
        ty += 13;
        context.fill(tx, ty, x + WIDTH - 12, ty + 1, DIVIDER);
        ty += 7;

        if (!stats.isEmpty()) {
            for (String stat : stats) {
                drawText(context, client, trim(stat, 34), tx, ty, TEXT);
                ty += 12;
                if (ty > y + height - 20) break;
            }
        } else {
            drawText(context, client, "Equipo AETHERIUM", tx, ty, MUTED);
            ty += 13;
        }

        if (!view.abilities().isEmpty() && ty < y + height - 16) {
            ty += 2;
            context.fill(tx, ty, x + WIDTH - 12, ty + 1, DIVIDER);
            ty += 5;
            drawText(context, client, "HABILIDADES", tx, ty, GOLD);
            ty += 12;
            for (String ability : view.abilities()) {
                if (ty > y + height - 13) break;
                drawText(context, client, "✦ " + trim(ability, 29), tx, ty, TEXT);
                ty += 11;
            }
        }

        if (!view.provenance().isBlank() && ty < y + height - 12) {
            drawText(context, client, trim("Origen: " + view.provenance(), 32), tx, ty, MUTED);
        }

        // Keep the hovered icon visible and provide a small item-count accent.
        if (stack.getCount() > 1) {
            drawText(context, client, "×" + stack.getCount(), x + WIDTH - 25, y + 9, MUTED);
        }
    }

    private static void drawPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, BACKGROUND);
        context.fill(x + 2, y + 2, x + width - 2, y + height - 2, INNER);
        context.fill(x, y, x + width, y + 2, GOLD);
        context.fill(x, y + height - 2, x + width, y + height, GOLD);
        context.fill(x, y, x + 2, y + height, GOLD);
        context.fill(x + width - 2, y, x + width, y + height, GOLD);
        context.fill(x + 7, y + 6, x + 10, y + 9, GOLD);
        context.fill(x + width - 10, y + height - 9, x + width - 7, y + height - 6, GOLD);
    }

    private static void drawText(DrawContext context, MinecraftClient client,
                                 String value, int x, int y, int color) {
        context.drawText(client.textRenderer, Text.literal(value), x, y, color, true);
    }

    private static String categoryName(String category) {
        return switch (category.toLowerCase(java.util.Locale.ROOT)) {
            case "armor", "armour" -> "ARMADURA";
            case "shield" -> "ESCUDO";
            case "weapon" -> "ARMA DE FORJA";
            default -> "EQUIPO";
        };
    }

    private static String raritySuffix(String rarity, String level) {
        StringBuilder result = new StringBuilder();
        if (!rarity.isBlank()) result.append("  •  ").append(rarity.toUpperCase(java.util.Locale.ROOT));
        if (!level.isBlank()) result.append("  •  Nv. ").append(level);
        return result.toString();
    }

    private static String trim(String value, int max) {
        if (value == null || value.length() <= max) return value == null ? "" : value;
        return value.substring(0, Math.max(1, max - 1)) + "…";
    }
}
