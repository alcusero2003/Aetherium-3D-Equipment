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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Immutable runtime index for Genesis 2 equipment metadata.
 *
 * IDs are the integration contract between the Paper-side item metadata,
 * resource-pack assets and client renderers. Renderers must resolve by this
 * ID rather than by translated display names.
 */
public final class EquipmentCatalog {
    private static final Identifier FORGE_CATALOG =
            Identifier.of("aetherium", "catalog/forja.json");
    private static final Identifier ARMOR_CATALOG =
            Identifier.of("aetherium", "catalog/armaduras.json");

    private EquipmentCatalog() {
    }

    public record Entry(String id, String category, String title) {
        public String modelId() {
            return Identifier.of("aetherium", "item/" + pathOf(id)).toString();
        }

        public String textureId() {
            return Identifier.of("aetherium", "item/" + pathOf(id)).toString();
        }

        private static String pathOf(String id) {
            int separator = id.indexOf('/');
            return separator >= 0 ? id.substring(separator + 1) : id;
        }
    }

    public record Snapshot(List<Entry> forge, List<Entry> armor,
                           Map<String, Entry> byId) {
        public Snapshot {
            forge = List.copyOf(forge);
            armor = List.copyOf(armor);
            byId = Map.copyOf(byId);
        }

        public Optional<Entry> find(String stableId) {
            return Optional.ofNullable(byId.get(stableId));
        }

        public Optional<Entry> findForge(String path) {
            return find(path.startsWith("forja/") ? path : "forja/" + path);
        }

        public Optional<Entry> findArmor(String path) {
            return find(path.startsWith("armaduras/") ? path : "armaduras/" + path);
        }

        public boolean isCompleteGenesis2Roster() {
            return forge.size() == 250 && armor.size() == 20;
        }
    }

    public static Snapshot load(MinecraftClient client) {
        List<Entry> forge = readCatalog(client, FORGE_CATALOG, "forja/");
        List<Entry> armor = readCatalog(client, ARMOR_CATALOG, "armaduras/");
        Map<String, Entry> index = new LinkedHashMap<>();
        for (Entry entry : forge) {
            putUnique(index, entry);
        }
        for (Entry entry : armor) {
            putUnique(index, entry);
        }
        return new Snapshot(forge, armor, index);
    }

    private static void putUnique(Map<String, Entry> index, Entry entry) {
        Entry previous = index.putIfAbsent(entry.id(), entry);
        if (previous != null) {
            throw new IllegalStateException("Duplicate equipment ID: " + entry.id());
        }
    }

    private static List<Entry> readCatalog(MinecraftClient client,
                                           Identifier resourceId,
                                           String requiredPrefix) {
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
                if (!id.startsWith(requiredPrefix) || id.length() == requiredPrefix.length()) {
                    throw new IllegalStateException(
                            "Invalid stable equipment ID '" + id + "' in " + resourceId
                    );
                }
                String category = optionalString(asset, "category");
                if (category.isBlank() && requiredPrefix.equals("armaduras/")) {
                    category = "armor";
                }
                entries.add(new Entry(
                        id,
                        category,
                        optionalString(asset, "title")
                ));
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
