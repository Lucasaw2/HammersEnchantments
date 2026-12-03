package io.github.lucasaw2.hammersenchantments.recipe;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

public class HammerRecipes {
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RepairRecipe>> REPAIR_RECIPE_SERIALIZER =
            HammersEnchantments.RECIPE_SERIALIZERS.register("repair", () -> new SimpleCraftingRecipeSerializer<>(RepairRecipe::new));

    public static void init() {
    }
}
