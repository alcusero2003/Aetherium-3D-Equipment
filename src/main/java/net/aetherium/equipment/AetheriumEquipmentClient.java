package net.aetherium.equipment;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AetheriumEquipmentClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium_3d_equipment";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static EquipmentCatalog.Snapshot catalog;

    @Override
    public void onInitializeClient() {
        catalog = EquipmentCatalog.load(MinecraftClient.getInstance());
        LOGGER.info(
                "AETHERIUM 3D Equipment initialized: {} forge entries and {} armor pieces loaded.",
                catalog.forge().size(),
                catalog.armor().size()
        );
        if (catalog.forge().size() != 250 || catalog.armor().size() != 20) {
            LOGGER.warn(
                    "Expected 250 forge entries and 20 armor pieces. " +
                    "The Genesis 2 asset bundle may not have been included in this development run."
            );
        }
    }

    public static EquipmentCatalog.Snapshot getCatalog() {
        return catalog;
    }
}
