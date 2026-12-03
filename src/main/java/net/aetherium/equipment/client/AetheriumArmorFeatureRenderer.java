package net.aetherium.equipment.client;

import net.aetherium.equipment.AetheriumEquipmentClient;
import net.aetherium.equipment.EquipmentMetadata;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;

/**
 * First live-worn 3D equipment pass. It only renders stacks whose stable ID
 * resolves in the AETHERIUM catalog; unrelated vanilla armor is untouched.
 *
 * The Genesis 2 item models are reused as articulated attachment pieces. Each
 * slot is anchored at the corresponding player body height so limb animation
 * remains driven by the player's normal render state.
 */
public final class AetheriumArmorFeatureRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    public AetheriumArmorFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || AetheriumEquipmentClient.getCatalog() == null) return;

        renderSlot(state.equippedHeadStack, matrices, consumers, light, state, 1.48f, 0.62f);
        renderSlot(state.equippedChestStack, matrices, consumers, light, state, 1.02f, 0.72f);
        renderSlot(state.equippedLegsStack, matrices, consumers, light, state, 0.58f, 0.70f);
        renderSlot(state.equippedFeetStack, matrices, consumers, light, state, 0.12f, 0.58f);
    }

    private static void renderSlot(ItemStack stack, MatrixStack matrices,
                                   VertexConsumerProvider consumers, int light,
                                   PlayerEntityRenderState state, float y, float scale) {
        if (stack == null || stack.isEmpty()) return;
        if (EquipmentMetadata.resolve(stack, AetheriumEquipmentClient.getCatalog()).isEmpty()) return;

        matrices.push();
        matrices.translate(0.0, y, 0.0);
        matrices.scale(scale, scale, scale);
        MinecraftClient client = MinecraftClient.getInstance();
        client.getItemRenderer().renderItem(
                stack,
                ModelTransformationMode.NONE,
                light,
                OverlayTexture.DEFAULT_UV,
                matrices,
                consumers,
                client.world,
                state.id
        );
        matrices.pop();
    }
}
