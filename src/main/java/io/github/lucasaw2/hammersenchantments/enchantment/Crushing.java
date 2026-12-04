package io.github.lucasaw2.hammersenchantments.enchantment;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Crushing (hammers only): drops are crushed one step, e.g. cobblestone -> gravel -> sand.
 * The table is data/hammersenchantments/data_maps/item/crushing.json (editable with a datapack), in the same format
 * as the NeoForge version's data map: {"replace": false, "values": {"item or #tag": {"result": "item"}}, "remove": ["item or #tag"]}.
 */
public final class Crushing {
    private static final ResourceLocation FILE = HammersEnchantments.id("data_maps/item/crushing.json");

    /** What the datapacks said, in order (tags can only be resolved once the reload is over). */
    private static volatile List<Entry> entries = List.of();
    /** Built from {@link #entries} the first time it is needed after a reload. */
    private static volatile @Nullable Map<Item, Item> table;

    private record Entry(@Nullable ResourceLocation item, @Nullable TagKey<Item> tag, @Nullable Item result) {
    }

    private Crushing() {
    }

    public static void init() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new Loader());
    }

    private static final class Loader extends SimplePreparableReloadListener<List<Entry>> implements IdentifiableResourceReloadListener {
        @Override
        public ResourceLocation getFabricId() {
            return HammersEnchantments.id("crushing");
        }

        @Override
        protected List<Entry> prepare(ResourceManager manager, ProfilerFiller profiler) {
            return load(manager.getResourceStack(FILE));
        }

        @Override
        protected void apply(List<Entry> loaded, ResourceManager manager, ProfilerFiller profiler) {
            entries = List.copyOf(loaded);
            table = null;
        }
    }

    public static @Nullable Item result(Item item) {
        Map<Item, Item> current = table;
        if (current == null) {
            current = build(entries);
            table = current;
        }
        return current.get(item);
    }

    /** Reads every copy of the file, from the lowest priority pack to the highest. */
    private static List<Entry> load(List<Resource> stack) {
        List<Entry> result = new ArrayList<>();
        for (Resource resource : stack) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (GsonHelper.getAsBoolean(json, "replace", false)) {
                    result.clear();
                }
                JsonObject values = GsonHelper.getAsJsonObject(json, "values", new JsonObject());
                for (Map.Entry<String, JsonElement> value : values.entrySet()) {
                    JsonObject object = value.getValue().getAsJsonObject();
                    if (!object.has("result") && object.has("value")) {
                        object = object.getAsJsonObject("value"); // {"replace": ..., "value": {...}} form
                    }
                    ResourceLocation resultId = ResourceLocation.parse(GsonHelper.getAsString(object, "result"));
                    Item resultItem = BuiltInRegistries.ITEM.getOptional(resultId).orElse(null);
                    if (resultItem == null) {
                        HammersEnchantments.LOGGER.warn("Crushing: unknown result item {} in {}", resultId, resource.sourcePackId());
                        continue;
                    }
                    result.add(entry(value.getKey(), resultItem));
                }
                for (JsonElement removed : GsonHelper.getAsJsonArray(json, "remove", new com.google.gson.JsonArray())) {
                    result.add(entry(removed.getAsString(), null));
                }
            } catch (Exception e) {
                HammersEnchantments.LOGGER.error("Couldn't read {} from {}", FILE, resource.sourcePackId(), e);
            }
        }
        return result;
    }

    private static Entry entry(String key, @Nullable Item result) {
        if (key.startsWith("#")) {
            return new Entry(null, TagKey.create(Registries.ITEM, ResourceLocation.parse(key.substring(1))), result);
        }
        return new Entry(ResourceLocation.parse(key), null, result);
    }

    private static Map<Item, Item> build(List<Entry> list) {
        Map<Item, Item> map = new HashMap<>();
        for (Entry entry : list) {
            if (entry.item() != null) {
                BuiltInRegistries.ITEM.getOptional(entry.item()).ifPresent(item -> put(map, item, entry.result()));
            } else if (entry.tag() != null) {
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(entry.tag())) {
                    put(map, holder.value(), entry.result());
                }
            }
        }
        return map;
    }

    private static void put(Map<Item, Item> map, Item item, @Nullable Item result) {
        if (result == null) {
            map.remove(item);
        } else {
            map.put(item, result);
        }
    }
}
