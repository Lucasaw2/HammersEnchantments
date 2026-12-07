package io.github.lucasaw2.hammersenchantments;

import com.mojang.logging.LogUtils;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.enchantment.Crushing;
import io.github.lucasaw2.hammersenchantments.enchantment.ModAttachments;
import io.github.lucasaw2.hammersenchantments.enchantment.loot.ModLootModifiers;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import io.github.lucasaw2.hammersenchantments.hammer.HammersEnabledCondition;
import io.github.lucasaw2.hammersenchantments.network.ToggleAutoSmeltPayload;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import io.github.lucasaw2.hammersenchantments.recipe.HammerRecipes;
import io.github.lucasaw2.hammersenchantments.registry.ModRegistry;
import io.github.lucasaw2.hammersenchantments.registry.RegistryEntry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Main mod class. Fabric creates it once when the game starts and calls {@link #onInitialize()}.
 * <p>
 * Hammer code is a fork of Just Hammers by ErrorMikey / Nanite (GPLv3).
 */
public class HammersEnchantments implements ModInitializer {
    public static final String MOD_ID = "hammersenchantments";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static RegistryEntry<CreativeModeTab> TAB;

    @Override
    public void onInitialize() {
        // SERVER = gameplay settings decided by the server (config/hammersenchantments-server.toml) and sent to every player.
        // (The NeoForge 26.3 version uses the SYNCED type, which Forge Config API Port does not have: SERVER behaves the same.)
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SERVER, ModConfigs.COMMON_SPEC);
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
        // STARTUP = read once when the game starts, before the recipes (used by the "hammers" switch)
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.STARTUP, ModConfigs.STARTUP_SPEC);

        HammerItems.init();
        Ascension.init();
        HammerRecipes.init();
        ModAttachments.init();
        ModLootModifiers.init();
        Crushing.init();
        ResourceConditions.register(HammersEnabledCondition.TYPE);
        ModTriggers.init();

        TAB = ModRegistry.register(BuiltInRegistries.CREATIVE_MODE_TAB, "main", () -> FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + MOD_ID))
                .icon(() -> ModConfigs.hammersEnabled() ? new ItemStack(HammerItems.DIAMOND_FIVE_DESTROY_HAMMER.get()) : new ItemStack(Items.ENCHANTED_BOOK))
                .displayItems((params, output) -> {
                    ModRegistry.items().stream().filter(item -> item != Ascension.TOME).forEach(item -> output.accept(item.get()));
                    Ascension.ascendable(params.holders()).forEach(enchantment -> output.accept(Ascension.tome(enchantment)));
                })
                .build());

        ToggleAutoSmeltPayload.register();
        ModEvents.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
