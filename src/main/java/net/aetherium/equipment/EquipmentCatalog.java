package net.aetherium.equipment;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads the Genesis 2 equipment catalogs from the bundled client resources.
 * Catalog IDs remain the stable bridge between server-issued item metadata,
 * generated model resources and client-side render features.
 */
public final class EquipmentCatalog {
    private static final Identifier FORGE_CATALOG =
            Identifier.of("aetherium", "catalog/forja.json");
    private static final Identifier ARMOR_CATALOG =
            Identifier.of("aetherium", "catalog/armaduras.json");

    private EquipmentCatalog() {
    }

    public record Entry(String id, String category, String title) {
    }

    public record Snapshot(List<Entry> forge, List<Entry> armor) {
        public Snapshot {
            forge = List.copyOf(forge);
            armor = List.copyOf(armor);
        }
    }

    public static Snapshot load(MinecraftClient client) {
        return new Snapshot(
                readCatalog(client, FORGE_CATALOG),
                readCatalog(client, ARMOR_CATALOG)
        );
    }

    private static List<Entry> readCatalog(MinecraftClient client, Identifier resourceId) {
        Optional<Resource> resource = client.getResourceManager().getResource(resourceId);
        if (resource.isEmpty()) {
            AetheriumEquipmentClient.LOGGER.warn(
                    "Equipment catalog is not bundled yet: {}", resourceId
            );
            return List.of();
        }

        try (InputStreamReader reader = new InputStreamReader(
                resource.get().getInputStream(), StandardCharsets.UTF_8
        )) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray assets = root.getAsJsonArray("assets");
            if (assets == null) {
                throw new IllegalStateException("Catalog has no assets array: " + resourceId);
            }

            List<Entry> entries = new ArrayList<>(assets.size());
            for (JsonElement element : assets) {
                JsonObject asset = element.getAsJsonObject();
                String id = requiredString(asset, "id", resourceId);
                String category = optionalString(asset, "category");
                String title = optionalString(asset, "title");
                entries.add(new Entry(id, category, title));
            }
            return List.copyOf(entries);
        } catch (Exception exception) {
            AetheriumEquipmentClient.LOGGER.error(
                    "Could not read equipment catalog {}", resourceId, exception
            );
            return List.of();
        }
    }

    private static String requiredString(JsonObject object, String key, Identifier source) {
        String value = optionalString(object, key);
        if (value.isBlank()) {
            throw new IllegalStateException("Missing '" + key + "' in " + source);
        }
        return value;
    }

    private static String optionalString(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }
}
