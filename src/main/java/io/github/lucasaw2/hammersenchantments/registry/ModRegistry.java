package io.github.lucasaw2.hammersenchantments.registry;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Registers the mod's content in the vanilla registries (Fabric version of NeoForge's DeferredRegister).
 * Must only be used while the mod initialises.
 */
public final class ModRegistry {
    private static final List<RegistryEntry<? extends Item>> ITEMS = new ArrayList<>();

    private ModRegistry() {
    }

    /** Every item of the mod, in registration order (used by the creative tab). */
    public static List<RegistryEntry<? extends Item>> items() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static <T extends Item> RegistryEntry<T> item(String name, Function<Item.Properties, T> factory) {
        return item(name, factory, UnaryOperator.identity());
    }

    public static <T extends Item> RegistryEntry<T> item(String name, Function<Item.Properties, T> factory, UnaryOperator<Item.Properties> properties) {
        ResourceLocation id = HammersEnchantments.id(name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        T item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.apply(new Item.Properties())));
        RegistryEntry<T> entry = new RegistryEntry<>(id, item);
        ITEMS.add(entry);
        return entry;
    }

    public static RegistryEntry<Item> simpleItem(String name) {
        return item(name, Item::new);
    }

    public static <T> RegistryEntry<DataComponentType<T>> component(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, () -> builder.apply(DataComponentType.builder()).build());
    }

    public static <R, T extends R> RegistryEntry<T> register(Registry<R> registry, String name, Supplier<T> value) {
        ResourceLocation id = HammersEnchantments.id(name);
        return new RegistryEntry<>(id, Registry.register(registry, id, value.get()));
    }
}
