package net.aetherium.equipment.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Client-only equipment showcase. It renders the real local player model with
 * the currently equipped gear; it does not replace server-side equipment data.
 */
public final class EquipmentPreviewScreen extends Screen {
    private static final int PANEL = 0xF20B0B14;
    private static final int PANEL_INNER = 0xE9161723;
    private static final int GOLD = 0xFFE3C27B;
    private static final int MUTED = 0xFFBDB8C9;
    private float dragYaw;
    private boolean dragging;
    private double lastMouseX;

    public EquipmentPreviewScreen() {
        super(Text.literal("AETHERIUM • Arsenal celestial"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = Math.max(12, width / 2 - 174);
        int top = Math.max(12, height / 2 - 112);
        int right = Math.min(width - 12, left + 348);
        int bottom = Math.min(height - 12, top + 224);

        context.fill(left, top, right, bottom, PANEL);
        context.fill(left + 2, top + 2, right - 2, bottom - 2, PANEL_INNER);
        context.fill(left, top, right, top + 2, GOLD);
        context.fill(left, bottom - 2, right, bottom, GOLD);
        context.drawText(textRenderer, "AETHERIUM", left + 14, top + 12, GOLD, true);
        context.drawText(textRenderer, "VISTA DE EQUIPO", left + 14, top + 26, MUTED, true);

        if (client != null && client.player != null) {
            int modelCenterX = left + 165;
            int modelTop = top + 44;
            int modelBottom = bottom - 17;
            InventoryScreen.drawEntity(
                    context,
                    modelCenterX - 34, modelTop,
                    modelCenterX + 34, modelBottom,
                    58, dragYaw + (float) (modelCenterX - mouseX),
                    (float) (modelTop + 45 - mouseY),
                    0.0f,
                    client.player
            );
            drawEquipmentColumn(context, left + 14, top + 52);
            drawEquipmentColumn(context, right - 105, top + 52);
        }

        context.drawText(textRenderer, "Arrastra sobre el personaje para girar • O para abrir/cerrar",
                left + 14, bottom - 14, MUTED, true);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawEquipmentColumn(DrawContext context, int x, int y) {
        if (client == null || client.player == null) return;
        List<EquipmentSlot> slots = x < width / 2
                ? List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST)
                : List.of(EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
        int row = 0;
        for (EquipmentSlot slot : slots) {
            int itemY = y + row * 34;
            context.fill(x, itemY, x + 88, itemY + 29, 0xB8272836);
            ItemStack stack = client.player.getEquippedStack(slot);
            context.drawItem(stack, x + 5, itemY + 5);
            context.drawText(textRenderer, slotName(slot), x + 27, itemY + 10, MUTED, true);
            row++;
        }
    }

    private static String slotName(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> "Cabeza";
            case CHEST -> "Pecho";
            case LEGS -> "Piernas";
            case FEET -> "Botas";
            case MAINHAND -> "Mano";
            case OFFHAND -> "Secundaria";
            default -> slot.getName();
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && client != null && client.player != null) {
            dragging = true;
            lastMouseX = mouseX;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            dragYaw += (float) (mouseX - lastMouseX) * 0.8f;
            lastMouseX = mouseX;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
