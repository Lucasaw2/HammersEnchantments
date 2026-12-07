package io.github.lucasaw2.hammersenchantments;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.enchantment.Crushing;
import io.github.lucasaw2.hammersenchantments.enchantment.ModAttachments;
import io.github.lucasaw2.hammersenchantments.enchantment.loot.ModLootModifiers;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import io.github.lucasaw2.hammersenchantments.hammer.HammersEnabledCondition;
import io.github.lucasaw2.hammersenchantments.recipe.HammerRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.slf4j.Logger;

/**
 * Main mod class. NeoForge creates it once when the game starts.
 * <p>
 * Hammer code is a fork of Just Hammers by ErrorMikey / Nanite (GPLv3).
 */
@Mod(HammersEnchantments.MOD_ID)
public class HammersEnchantments {
    public static final String MOD_ID = "hammersenchantments";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, MOD_ID);
    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<HammersEnabledCondition>> HAMMERS_ENABLED = CONDITIONS.register("hammers_enabled", () -> HammersEnabledCondition.CODEC);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + MOD_ID))
            .icon(() -> ModConfigs.hammersEnabled() ? new ItemStack(HammerItems.DIAMOND_FIVE_DESTROY_HAMMER.get()) : new ItemStack(Items.ENCHANTED_BOOK))
            .displayItems((params, output) -> {
                ITEMS.getEntries().stream().filter(item -> item != Ascension.TOME).forEach(item -> output.accept(item.get()));
                Ascension.ascendable(params.holders()).forEach(enchantment -> output.accept(Ascension.tome(enchantment)));
            })
            .build());

    public HammersEnchantments(IEventBus modBus, ModContainer container) {
        HammerItems.init();
        Ascension.init();
        HammerRecipes.init();

        ITEMS.register(modBus);
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        Ascension.COMPONENTS.register(modBus);
        ModLootModifiers.SERIALIZERS.register(modBus);
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(Crushing.DATA_MAP));
        CREATIVE_TABS.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        CONDITIONS.register(modBus);
        ModTriggers.TRIGGERS.register(modBus);

        // SERVER = gameplay settings decided by the server (config/, can be overridden per world in serverconfig/) and sent to every player
        container.registerConfig(ModConfig.Type.SERVER, ModConfigs.COMMON_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
        // STARTUP = read once when the game starts, before the recipes (used by the "hammers" switch)
        container.registerConfig(ModConfig.Type.STARTUP, ModConfigs.STARTUP_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
