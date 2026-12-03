package net.aetherium.equipment.client;

import net.aetherium.equipment.AetheriumEquipmentClient;
import net.aetherium.equipment.EquipmentMetadata;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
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
 * Articulated attachment pass for catalog-marked AETHERIUM armor.
 *
 * Each attachment inherits the corresponding vanilla player ModelPart pivot
 * and rotation. This keeps head, torso, leg and foot pieces synchronized with
 * the player's animation instead of placing every item at a fixed world height.
 * The Genesis item model is still used as the mesh; dedicated fitted armor
 * shells and slim/classic geometry variants remain a later asset pass.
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

        PlayerEntityModel model = getContextModel();

        renderAttached(state.equippedHeadStack, model.head, matrices, consumers, light, state, 0.62f);
        renderAttached(state.equippedChestStack, model.body, matrices, consumers, light, state, 0.72f);

        // Leg armor follows each independently animated leg; boots follow the
        // corresponding foot/leg pivot so walking and crouching stay aligned.
        renderAttached(state.equippedLegsStack, model.leftLeg, matrices, consumers, light, state, 0.43f);
        renderAttached(state.equippedLegsStack, model.rightLeg, matrices, consumers, light, state, 0.43f);
        renderAttached(state.equippedFeetStack, model.leftLeg, matrices, consumers, light, state, 0.34f);
        renderAttached(state.equippedFeetStack, model.rightLeg, matrices, consumers, light, state, 0.34f);
    }

    private static void renderAttached(ItemStack stack, ModelPart anchor,
                                       MatrixStack matrices, VertexConsumerProvider consumers,
                                       int light, PlayerEntityRenderState state, float scale) {
        if (stack == null || stack.isEmpty()) return;
        if (EquipmentMetadata.resolve(stack, AetheriumEquipmentClient.getCatalog()).isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        matrices.push();
        anchor.rotate(matrices);
        matrices.scale(scale, scale, scale);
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
