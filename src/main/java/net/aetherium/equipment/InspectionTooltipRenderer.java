package net.aetherium.equipment;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Responsive AETHERIUM inspection card for explicitly marked equipment. */
public final class InspectionTooltipRenderer {
    private static final int WIDTH = 232;
    private static final int BACKGROUND = 0xF20A0A11;
    private static final int INNER = 0xE0131420;
    private static final int TEXT = 0xFFF1EDF8;
    private static final int MUTED = 0xFFB8B4C5;
    private static final int SEPARATOR = 0xFF514B61;

    private InspectionTooltipRenderer() {
    }

    public static void render(DrawContext context, ItemStack stack,
                              EquipmentMetadata.Resolved resolved, EquipmentComparison.Result comparison, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.textRenderer == null) return;

        EquipmentCatalog.Entry entry = resolved.entry();
        EquipmentMetadata.View view = resolved.view();
        int accent = rarityColor(view.rarity());
        String name = view.displayName().isBlank() ? entry.title() : view.displayName();
        String category = categoryName(entry.category());

        List<Map.Entry<String, String>> stats = new ArrayList<>(view.stats().entrySet());
        int abilityLines = view.abilities().size();
        int height = 58 + stats.size() * 13
                + (abilityLines == 0 ? 0 : 23 + abilityLines * 12)
                + (comparison == null ? 0 : 27 + comparison.rows().size() * 12)
                + (view.provenance().isBlank() ? 0 : 18);
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        height = Math.min(height, Math.max(86, screenH - 12));

        int x = mouseX + 18;
        int y = mouseY + 12;
        if (x + WIDTH > screenW - 6) x = mouseX - WIDTH - 16;
        x = Math.max(6, Math.min(x, screenW - WIDTH - 6));
        if (y + height > screenH - 6) y = screenH - height - 6;
        y = Math.max(6, y);

        drawPanel(context, x, y, WIDTH, height, accent);
        int left = x + 12;
        int right = x + WIDTH - 12;
        int top = y + 9;

        // Item icon and identity header.
        context.fill(right - 31, top - 1, right, top + 30, 0xFF252331);
        context.fill(right - 31, top - 1, right, top + 1, accent);
        context.drawItem(stack, right - 27, top + 3);
        drawText(context, client, trim(name, 24), left, top, accent);
        top += 13;
        drawText(context, client, category + raritySuffix(view.rarity(), view.level()),
                left, top, MUTED);
        top += 13;
        context.fill(left, top, right, top + 1, SEPARATOR);
        top += 7;

        if (stats.isEmpty()) {
            drawText(context, client, "Equipo AETHERIUM", left, top, MUTED);
            top += 14;
        } else {
            int valueX = x + 139;
            for (Map.Entry<String, String> stat : stats) {
                if (top > y + height - 18) break;
                drawText(context, client, trim(stat.getKey(), 20), left, top, MUTED);
                String value = trim(stat.getValue(), 12);
                int valueWidth = client.textRenderer.getWidth(value);
                drawText(context, client, value, Math.max(valueX, right - valueWidth), top, TEXT);
                top += 13;
            }
        }

        if (comparison != null && top < y + height - 25) {
            top += 2;
            context.fill(left, top, right, top + 1, SEPARATOR);
            top += 6;
            drawText(context, client, "COMPARADO CON TU EQUIPO", left, top, accent);
            top += 13;
            drawText(context, client, trim(comparison.equippedName(), 31), left, top, MUTED);
            top += 12;
            for (EquipmentComparison.Row row : comparison.rows()) {
                if (top > y + height - 14) break;
                drawText(context, client, trim(row.label(), 14), left, top, MUTED);
                String delta = row.delta();
                int color = row.improvement() ? 0xFF78D69A : 0xFFFF8585;
                int deltaWidth = client.textRenderer.getWidth(delta);
                drawText(context, client, delta, right - deltaWidth, top, color);
                top += 12;
            }
        }

        if (!view.abilities().isEmpty() && top < y + height - 17) {
            top += 2;
            context.fill(left, top, right, top + 1, SEPARATOR);
            top += 6;
            drawText(context, client, "HABILIDADES Y RASGOS", left, top, accent);
            top += 13;
            for (String ability : view.abilities()) {
                if (top > y + height - 14) break;
                drawText(context, client, "✦ " + trim(ability, 31), left, top, TEXT);
                top += 12;
            }
        }

        if (!view.provenance().isBlank() && top < y + height - 12) {
            drawText(context, client, trim("Origen: " + view.provenance(), 34),
                    left, top, MUTED);
        }
        if (stack.getCount() > 1) {
            String count = "×" + stack.getCount();
            int countWidth = client.textRenderer.getWidth(count);
            drawText(context, client, count, right - countWidth, y + height - 13, MUTED);
        }
    }

    private static void drawPanel(DrawContext context, int x, int y, int width,
                                  int height, int accent) {
        context.fill(x, y, x + width, y + height, BACKGROUND);
        context.fill(x + 2, y + 2, x + width - 2, y + height - 2, INNER);
        context.fill(x, y, x + width, y + 2, accent);
        context.fill(x, y + height - 2, x + width, y + height, accent);
        context.fill(x, y, x + 2, y + height, accent);
        context.fill(x + width - 2, y, x + width, y + height, accent);
        context.fill(x + 7, y + 6, x + 10, y + 9, accent);
        context.fill(x + width - 10, y + height - 9, x + width - 7, y + height - 6, accent);
    }

    private static void drawText(DrawContext context, MinecraftClient client,
                                 String value, int x, int y, int color) {
        context.drawText(client.textRenderer, Text.literal(value), x, y, color, true);
    }

    private static int rarityColor(String rarity) {
        return switch (rarity.toLowerCase(java.util.Locale.ROOT)) {
            case "common", "comun", "común" -> 0xFFB8B8B8;
            case "uncommon", "poco_comun", "poco común" -> 0xFF79C77A;
            case "rare", "raro" -> 0xFF68A9F2;
            case "epic", "epico", "épico" -> 0xFFB58AE8;
            case "legendary", "legendario" -> 0xFFFFC66D;
            case "mythic", "mitico", "mítico", "divine", "divino" -> 0xFFFFE39A;
            default -> 0xFFE2C27A;
        };
    }

    private static String categoryName(String category) {
        return switch (category.toLowerCase(java.util.Locale.ROOT)) {
            case "armor", "armour", "armadura" -> "ARMADURA";
            case "shield", "escudo" -> "ESCUDO";
            case "bow", "ranged", "arco" -> "ARMA A DISTANCIA";
            case "staff", "magic", "magia" -> "ARMA MÁGICA";
            case "weapon", "melee", "arma" -> "ARMA DE FORJA";
            default -> "EQUIPO AETHERIUM";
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
