package net.aetherium.equipment.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Procedural fitted armor shells. The shells are independent 3D cuboid meshes
 * attached to the player's animated body parts, not item-display transforms.
 * Five silhouettes/palettes are selected by the Genesis armor stable ID.
 */
final class ArticulatedArmorModels {
    enum Part { HEAD, CHEST, ARM, LEG, BOOT }

    private record Style(float red, float green, float blue, int motif) { }
    private record CacheKey(String set, Part part) { }

    private static final Identifier ARMOR_TEXTURE =
            Identifier.of("minecraft", "textures/models/armor/iron_layer_1.png");
    private static final Map<CacheKey, ModelPart> CACHE = new ConcurrentHashMap<>();

    private ArticulatedArmorModels() { }

    static void render(String stableId, Part part, ModelPart anchor,
                       MatrixStack matrices, VertexConsumerProvider consumers,
                       int light) {
        Style style = styleFor(stableId);
        String set = setFor(stableId);
        ModelPart shell = CACHE.computeIfAbsent(new CacheKey(set, part),
                key -> build(key.part(), style.motif()));

        matrices.push();
        anchor.rotate(matrices);
        int tint = 0xFF000000
                | (Math.round(style.red() * 255.0f) << 16)
                | (Math.round(style.green() * 255.0f) << 8)
                | Math.round(style.blue() * 255.0f);
        shell.render(matrices,
                consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ARMOR_TEXTURE)),
                light, OverlayTexture.DEFAULT_UV, tint);
        matrices.pop();
    }

    private static String setFor(String id) {
        String value = id.toLowerCase(java.util.Locale.ROOT);
        if (value.contains("trono") || value.contains("celestial")) return "trono";
        if (value.contains("dragon") || value.contains("dragón") || value.contains("emperador")) return "dragon";
        if (value.contains("abismo") || value.contains("eterno")) return "abismo";
        if (value.contains("jade") || value.contains("guardian")) return "jade";
        if (value.contains("coloso") || value.contains("ancestral")) return "coloso";
        return "legacy";
    }

    private static Style styleFor(String id) {
        return switch (setFor(id)) {
            case "trono" -> new Style(0.92f, 0.78f, 0.43f, 0);
            case "dragon" -> new Style(0.72f, 0.24f, 0.16f, 1);
            case "abismo" -> new Style(0.48f, 0.40f, 0.72f, 2);
            case "jade" -> new Style(0.28f, 0.72f, 0.55f, 3);
            case "coloso" -> new Style(0.62f, 0.65f, 0.70f, 4);
            default -> new Style(0.78f, 0.80f, 0.84f, 0);
        };
    }

    private static ModelPart build(Part part, int motif) {
        ModelPartBuilder mesh = ModelPartBuilder.create().uv(0, 0);
        switch (part) {
            case HEAD -> {
                mesh.cuboid(-4.5f, -8.5f, -4.5f, 9.0f, 9.0f, 9.0f);
                mesh.uv(0, 16).cuboid(-4.7f, -3.2f, -4.9f, 9.4f, 2.0f, 1.0f);
                if (motif == 0) {
                    mesh.uv(24, 0).cuboid(-1.0f, -10.5f, -2.0f, 2.0f, 3.0f, 2.0f);
                    mesh.uv(32, 0).cuboid(-5.2f, -7.0f, -1.0f, 1.4f, 4.0f, 1.4f);
                    mesh.uv(32, 0).cuboid(3.8f, -7.0f, -1.0f, 1.4f, 4.0f, 1.4f);
                } else if (motif == 1) {
                    mesh.uv(24, 0).cuboid(-4.8f, -7.5f, -1.5f, 1.8f, 5.0f, 3.0f);
                    mesh.uv(24, 0).cuboid(3.0f, -7.5f, -1.5f, 1.8f, 5.0f, 3.0f);
                    mesh.uv(36, 0).cuboid(-1.5f, -10.0f, -2.0f, 3.0f, 3.0f, 2.0f);
                } else if (motif == 2) {
                    mesh.uv(24, 0).cuboid(-5.0f, -7.0f, -1.0f, 2.0f, 5.0f, 2.0f);
                    mesh.uv(24, 0).cuboid(3.0f, -7.0f, -1.0f, 2.0f, 5.0f, 2.0f);
                    mesh.uv(36, 0).cuboid(-1.0f, -9.5f, -4.8f, 2.0f, 5.0f, 1.5f);
                } else if (motif == 3) {
                    mesh.uv(24, 0).cuboid(-5.0f, -6.0f, -2.0f, 2.0f, 4.0f, 3.0f);
                    mesh.uv(24, 0).cuboid(3.0f, -6.0f, -2.0f, 2.0f, 4.0f, 3.0f);
                    mesh.uv(36, 0).cuboid(-1.5f, -9.5f, -2.0f, 3.0f, 2.0f, 2.0f);
                } else {
                    mesh.uv(24, 0).cuboid(-5.5f, -5.5f, -2.5f, 2.5f, 5.0f, 4.0f);
                    mesh.uv(24, 0).cuboid(3.0f, -5.5f, -2.5f, 2.5f, 5.0f, 4.0f);
                }
            }
            case CHEST -> {
                mesh.cuboid(-4.5f, -1.0f, -2.8f, 9.0f, 13.0f, 5.6f);
                mesh.uv(0, 20).cuboid(-3.5f, 1.0f, -3.2f, 7.0f, 8.0f, 1.0f);
                mesh.uv(20, 20).cuboid(-4.8f, -1.5f, -2.8f, 3.2f, 3.5f, 5.6f);
                mesh.uv(20, 20).cuboid(1.6f, -1.5f, -2.8f, 3.2f, 3.5f, 5.6f);
                if (motif == 0 || motif == 3) {
                    mesh.uv(36, 16).cuboid(-1.0f, 1.0f, -3.7f, 2.0f, 7.0f, 1.0f);
                    mesh.uv(40, 16).cuboid(-3.0f, 8.0f, -3.4f, 6.0f, 2.0f, 1.0f);
                } else if (motif == 1) {
                    mesh.uv(36, 16).cuboid(-1.5f, 1.0f, -3.7f, 3.0f, 5.0f, 1.2f);
                    mesh.uv(40, 16).cuboid(-4.8f, 2.0f, -2.8f, 1.5f, 8.0f, 4.0f);
                    mesh.uv(40, 16).cuboid(3.3f, 2.0f, -2.8f, 1.5f, 8.0f, 4.0f);
                } else if (motif == 2) {
                    mesh.uv(36, 16).cuboid(-3.0f, 3.0f, -3.8f, 6.0f, 2.0f, 1.2f);
                    mesh.uv(36, 16).cuboid(-2.0f, 6.0f, -3.8f, 4.0f, 2.0f, 1.2f);
                } else {
                    mesh.uv(36, 16).cuboid(-4.8f, 3.0f, -3.5f, 9.6f, 4.0f, 1.2f);
                    mesh.uv(36, 16).cuboid(-5.0f, -1.0f, -2.8f, 10.0f, 2.0f, 5.6f);
                }
            }
            case ARM -> {
                mesh.cuboid(-2.6f, -2.0f, -2.6f, 5.2f, 5.0f, 5.2f);
                mesh.uv(20, 20).cuboid(-2.2f, 2.0f, -2.3f, 4.4f, 9.0f, 4.6f);
                if (motif == 0 || motif == 3) {
                    mesh.uv(36, 16).cuboid(-3.0f, -2.5f, -3.0f, 6.0f, 2.5f, 6.0f);
                } else if (motif == 1 || motif == 4) {
                    mesh.uv(36, 16).cuboid(-3.2f, -2.5f, -3.2f, 6.4f, 3.5f, 6.4f);
                    mesh.uv(40, 16).cuboid(-2.8f, 4.0f, -2.8f, 5.6f, 2.0f, 5.6f);
                } else {
                    mesh.uv(36, 16).cuboid(-3.0f, -2.5f, -3.0f, 6.0f, 2.0f, 6.0f);
                    mesh.uv(40, 16).cuboid(-2.5f, 6.0f, -2.5f, 5.0f, 2.0f, 5.0f);
                }
            }
            case LEG -> {
                mesh.cuboid(-2.6f, -0.5f, -2.6f, 5.2f, 8.0f, 5.2f);
                mesh.uv(20, 20).cuboid(-2.9f, 5.0f, -2.9f, 5.8f, 3.0f, 5.8f);
                if (motif == 1 || motif == 4) {
                    mesh.uv(36, 16).cuboid(-3.0f, 1.0f, -3.0f, 6.0f, 2.0f, 6.0f);
                } else if (motif == 2) {
                    mesh.uv(36, 16).cuboid(-2.9f, 2.0f, -3.2f, 5.8f, 4.0f, 1.0f);
                } else {
                    mesh.uv(36, 16).cuboid(-2.8f, 1.0f, -2.9f, 5.6f, 1.5f, 5.8f);
                }
            }
            case BOOT -> {
                mesh.cuboid(-2.8f, 6.0f, -3.2f, 5.6f, 5.5f, 6.2f);
                mesh.uv(20, 20).cuboid(-3.0f, 8.0f, -3.4f, 6.0f, 2.0f, 6.6f);
                if (motif == 0) {
                    mesh.uv(36, 16).cuboid(-3.2f, 10.5f, -4.0f, 6.4f, 1.0f, 2.0f);
                } else if (motif == 1) {
                    mesh.uv(36, 16).cuboid(-3.0f, 6.0f, -3.8f, 6.0f, 2.0f, 1.2f);
                } else if (motif == 2) {
                    mesh.uv(36, 16).cuboid(-3.0f, 10.0f, -3.8f, 6.0f, 1.5f, 1.2f);
                } else if (motif == 4) {
                    mesh.uv(36, 16).cuboid(-3.4f, 6.0f, -3.6f, 6.8f, 3.0f, 1.0f);
                }
            }
        }

        ModelData data = new ModelData();
        data.getRoot().addChild("armor_shell", mesh, ModelTransform.NONE);
        return data.getRoot().getChild("armor_shell").createPart(64, 32);
    }
}
