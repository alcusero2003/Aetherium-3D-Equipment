package net.aetherium.equipment.mixin;

import net.aetherium.equipment.AetheriumEquipmentClient;
import net.aetherium.equipment.EquipmentMetadata;
import net.aetherium.equipment.client.WeaponMotionEngine;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMotionMixin {
    @Inject(method="renderFirstPersonItem", at=@At("HEAD"))
    private void aetherium$animateMarkedWeapon(AbstractClientPlayerEntity player,float tickProgress,float pitch,
            Hand hand,float swingProgress,ItemStack stack,float equipProgress,MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,int light,CallbackInfo ci) {
        if (AetheriumEquipmentClient.getCatalog()==null) return;
        WeaponMotionEngine.updateShurikenRelease(player, stack, swingProgress);
        if (swingProgress<=0.001f) return;
        EquipmentMetadata.resolve(stack,AetheriumEquipmentClient.getCatalog()).ifPresent(resolved ->
            WeaponMotionEngine.animateFirstPerson(matrices,resolved,swingProgress,
                hand==Hand.MAIN_HAND?player.getMainArm():opposite(player.getMainArm())));
    }
    private static Arm opposite(Arm arm) { return arm==Arm.RIGHT?Arm.LEFT:Arm.RIGHT; }
}
