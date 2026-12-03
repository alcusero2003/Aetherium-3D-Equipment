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
                "AETHERIUM 3D Equipment initialized: {} forge entries, {} armor pieces, {} unique IDs.",
                catalog.forge().size(),
                catalog.armor().size(),
                catalog.byId().size()
        );
        if (!catalog.isCompleteGenesis2Roster()) {
            LOGGER.warn(
                    "Incomplete equipment roster: expected 250 forge entries and 20 armor pieces; found {} and {}.",
                    catalog.forge().size(),
                    catalog.armor().size()
            );
        } else {
            LOGGER.info("Genesis 2 equipment catalog is complete and ready for renderer lookup.");
        }
    }

    public static EquipmentCatalog.Snapshot getCatalog() {
        return catalog;
    }
}
