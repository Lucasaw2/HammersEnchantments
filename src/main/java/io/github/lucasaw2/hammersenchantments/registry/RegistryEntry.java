package io.github.lucasaw2.hammersenchantments.registry;

import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * Something this mod registered (item, data component...). Fabric registers things right away, so this only keeps
 * the value; it exists so the rest of the code can keep calling {@code get()} like the NeoForge version.
 */
public final class RegistryEntry<T> implements Supplier<T> {
    private final Identifier id;
    private final T value;

    RegistryEntry(Identifier id, T value) {
        this.id = id;
        this.value = value;
    }

    @Override
    public T get() {
        return value;
    }

    public Identifier id() {
        return id;
    }
}
