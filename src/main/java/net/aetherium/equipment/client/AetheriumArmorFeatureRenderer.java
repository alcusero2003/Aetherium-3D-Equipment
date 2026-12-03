package net.aetherium.equipment.client;

import net.aetherium.equipment.AetheriumEquipmentClient;
import net.aetherium.equipment.EquipmentMetadata;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

/**
 * Renders dedicated 3D armor shells on the animated player model.
 * Only stacks carrying a stable ID present in the AETHERIUM armor catalog
 * are rendered; ordinary vanilla armor and weapons are left untouched.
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

        renderPiece(state.equippedHeadStack, ArticulatedArmorModels.Part.HEAD,
                model.head, matrices, consumers, light);

        ItemStack chest = state.equippedChestStack;
        if (renderPiece(chest, ArticulatedArmorModels.Part.CHEST,
                model.body, matrices, consumers, light)) {
            renderPiece(chest, ArticulatedArmorModels.Part.ARM,
                    model.leftArm, matrices, consumers, light);
            renderPiece(chest, ArticulatedArmorModels.Part.ARM,
                    model.rightArm, matrices, consumers, light);
        }

        ItemStack legs = state.equippedLegsStack;
        if (renderPiece(legs, ArticulatedArmorModels.Part.LEG,
                model.leftLeg, matrices, consumers, light)) {
            renderPiece(legs, ArticulatedArmorModels.Part.LEG,
                    model.rightLeg, matrices, consumers, light);
        }

        ItemStack feet = state.equippedFeetStack;
        if (renderPiece(feet, ArticulatedArmorModels.Part.BOOT,
                model.leftLeg, matrices, consumers, light)) {
            renderPiece(feet, ArticulatedArmorModels.Part.BOOT,
                    model.rightLeg, matrices, consumers, light);
        }
    }

    private static boolean renderPiece(ItemStack stack, ArticulatedArmorModels.Part part,
                                       net.minecraft.client.model.ModelPart anchor,
                                       MatrixStack matrices, VertexConsumerProvider consumers,
                                       int light) {
        if (stack == null || stack.isEmpty()) return false;
        var resolved = EquipmentMetadata.resolve(stack, AetheriumEquipmentClient.getCatalog());
        if (resolved.isEmpty() || !resolved.get().entry().id().startsWith("armaduras/")) return false;

        ArticulatedArmorModels.render(resolved.get().entry().id(), part, anchor,
                matrices, consumers, light);
        return true;
    }
}
