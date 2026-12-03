package net.aetherium.equipment.mixin;

import net.aetherium.equipment.AetheriumEquipmentClient;
import net.aetherium.equipment.EquipmentMetadata;
import net.aetherium.equipment.EquipmentComparison;
import net.minecraft.client.MinecraftClient;
import net.aetherium.equipment.InspectionTooltipRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces vanilla hover text only for items with a verified AETHERIUM ID marker. */
@Mixin(HandledScreen.class)
public abstract class HandledScreenTooltipMixin {
    @Shadow @Nullable private Slot getSlotAt(double mouseX, double mouseY) {
        throw new AssertionError("Mixin shadow");
    }

    @Inject(method = "drawMouseoverTooltip", at = @At("HEAD"), cancellable = true)
    private void aetherium$renderInspection(DrawContext context, int mouseX, int mouseY,
                                            CallbackInfo callback) {
        Slot slot = getSlotAt(mouseX, mouseY);
        if (slot == null || AetheriumEquipmentClient.getCatalog() == null) return;

        EquipmentMetadata.resolve(slot.getStack(), AetheriumEquipmentClient.getCatalog())
                .ifPresent(resolved -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    EquipmentComparison.Result comparison = client.player == null ? null
                            : EquipmentComparison.compare(resolved.entry(), resolved.view(),
                                    client.player, AetheriumEquipmentClient.getCatalog());
                    InspectionTooltipRenderer.render(context, slot.getStack(), resolved,
                            comparison, mouseX, mouseY);
                    callback.cancel();
                });
    }
}
