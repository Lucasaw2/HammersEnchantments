package io.github.lucasaw2.hammersenchantments.enchantment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

/**
 * Crushing (hammers only): drops are crushed one step, e.g. cobblestone -> gravel -> sand.
 * The table is a NeoForge data map: data/hammersenchantments/data_maps/item/crushing.json (editable with a datapack).
 */
public final class Crushing {
    public record Result(Item result) {
        public static final Codec<Result> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter(Result::result)
        ).apply(instance, Result::new));
    }

    public static final DataMapType<Item, Result> DATA_MAP = DataMapType.builder(HammersEnchantments.id("crushing"), Registries.ITEM, Result.CODEC).build();

    public static @Nullable Item result(Item item) {
        Result result = item.builtInRegistryHolder().getData(DATA_MAP);
        return result == null ? null : result.result();
    }

    private Crushing() {
    }
}
