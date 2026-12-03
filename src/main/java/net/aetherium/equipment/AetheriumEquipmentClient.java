package net.aetherium.equipment;

import net.aetherium.equipment.client.EquipmentPreviewScreen;
import net.aetherium.equipment.client.AetheriumArmorFeatureRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AetheriumEquipmentClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium_3d_equipment";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static EquipmentCatalog.Snapshot catalog;
    private static KeyBinding previewKey;

    @Override
    public void onInitializeClient() {
        catalog = EquipmentCatalog.load(MinecraftClient.getInstance());
        LOGGER.info(
                "AETHERIUM 3D Equipment initialized: {} forge entries, {} armor pieces, {} unique IDs.",
                catalog.forge().size(), catalog.armor().size(), catalog.byId().size()
        );
        if (!catalog.isCompleteGenesis2Roster()) {
            LOGGER.warn(
                    "Incomplete equipment roster: expected 250 forge entries and 20 armor pieces; found {} and {}.",
                    catalog.forge().size(), catalog.armor().size()
            );
        } else {
            LOGGER.info("Genesis 2 equipment catalog is complete and ready for renderer lookup.");
        }

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new AetheriumArmorFeatureRenderer(playerRenderer));
            }
        });

        previewKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherium_equipment.preview",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.aetherium_equipment"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (previewKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new EquipmentPreviewScreen());
                }
            }
        });
    }

    public static EquipmentCatalog.Snapshot getCatalog() {
        return catalog;
    }
}
