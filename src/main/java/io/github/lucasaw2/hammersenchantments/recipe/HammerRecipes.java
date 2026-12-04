package io.github.lucasaw2.hammersenchantments.recipe;

import io.github.lucasaw2.hammersenchantments.registry.ModRegistry;
import io.github.lucasaw2.hammersenchantments.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public class HammerRecipes {
    public static final RegistryEntry<RecipeSerializer<RepairRecipe>> REPAIR_RECIPE_SERIALIZER =
            ModRegistry.register(BuiltInRegistries.RECIPE_SERIALIZER, "repair", () -> new SimpleCraftingRecipeSerializer<>(RepairRecipe::new));

    public static void init() {
    }
}
