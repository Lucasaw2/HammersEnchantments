package io.github.lucasaw2.hammersenchantments.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Something this mod registered (item, data component...). Fabric registers things right away, so this only keeps
 * the value; it exists so the rest of the code can keep calling {@code get()} like the NeoForge version.
 */
public final class RegistryEntry<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final T value;

    RegistryEntry(ResourceLocation id, T value) {
        this.id = id;
        this.value = value;
    }

    @Override
    public T get() {
        return value;
    }

    public ResourceLocation id() {
        return id;
    }
}
