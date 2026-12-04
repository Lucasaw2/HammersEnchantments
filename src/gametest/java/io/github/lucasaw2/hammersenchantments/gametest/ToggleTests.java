package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.FeatureToggles;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/**
 * The [features] config switches. Each test changes the config and puts it back in the same tick (try/finally),
 * so the other tests running at the same time never see a disabled enchantment.
 */
public final class ToggleTests {
    static void init() {
        GameTests.add("disabled_enchantment_has_no_effect", ToggleTests::noEffect);
        GameTests.add("disabled_enchantment_cannot_be_obtained", ToggleTests::notObtainable);
        GameTests.add("ascension_tome_switches", ToggleTests::ascension);
        GameTests.add("hammer_recipes_follow_startup_switch", ToggleTests::hammers);
    }

    private static void withDisabled(Runnable body, ResourceKey<Enchantment> key) {
        ModConfigs.setEnchantmentEnabled(key, false);
        try {
            body.run();
        } finally {
            ModConfigs.setEnchantmentEnabled(key, true);
        }
    }

    private static HolderLookup.RegistryLookup<Enchantment> enchantments(GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
    }

    private static int attributeModifiers(ItemStack stack, EquipmentSlot slot) {
        AtomicInteger count = new AtomicInteger();
        EnchantmentHelper.forEachModifier(stack, slot, (attribute, modifier) -> count.incrementAndGet());
        return count.get();
    }

    /** Vein Miner (read by this mod's code) and Vitality (a vanilla "attributes" effect) stop working, but stay on the item. */
    static void noEffect(GameTestHelper helper) {
        Holder<Enchantment> veinMiner = enchantments(helper).getOrThrow(ModEnchantments.VEIN_MINER);
        ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 2);
        ItemStack chestplate = enchanted(helper, Items.DIAMOND_CHESTPLATE, ModEnchantments.VITALITY, 2);
        check(helper, EnchantUtil.level(pickaxe, ModEnchantments.VEIN_MINER) == 2 && EnchantmentHelper.getItemEnchantmentLevel(veinMiner, pickaxe) == 2, "Vein Miner II not read when enabled");
        check(helper, attributeModifiers(chestplate, EquipmentSlot.CHEST) == 1, "Vitality gives no health when enabled");

        withDisabled(() -> {
            check(helper, EnchantUtil.level(pickaxe, ModEnchantments.VEIN_MINER) == 0, "A disabled Vein Miner is still read by the mod");
            check(helper, EnchantmentHelper.getItemEnchantmentLevel(veinMiner, pickaxe) == 0, "A disabled Vein Miner still has a gameplay level");
            check(helper, pickaxe.getEnchantments().getLevel(veinMiner) == 2, "The item lost its disabled enchantment");
        }, ModEnchantments.VEIN_MINER);
        withDisabled(() -> check(helper, attributeModifiers(chestplate, EquipmentSlot.CHEST) == 0, "A disabled Vitality still gives health"),
                ModEnchantments.VITALITY);

        check(helper, EnchantUtil.level(pickaxe, ModEnchantments.VEIN_MINER) == 2, "Vein Miner did not come back when enabled again");
        helper.succeed();
    }

    private static boolean offeredByTable(GameTestHelper helper, ItemStack item, ResourceKey<Enchantment> key) {
        for (int cost = 1; cost <= 80; cost++) {
            var results = EnchantmentHelper.getAvailableEnchantmentResults(cost, item, enchantments(helper).listElements().map(holder -> (Holder<Enchantment>) holder));
            if (results.stream().anyMatch(instance -> instance.enchantment.is(key))) {
                return true;
            }
        }
        return false;
    }

    /** Librarian book trade (1.21.1: picks an enchantment of the "tradeable" tag by itself, not through enchant_randomly). */
    private static boolean soldByLibrarian(GameTestHelper helper, ResourceKey<Enchantment> key) {
        var trade = new VillagerTrades.EnchantBookForEmeralds(1, EnchantmentTags.TRADEABLE);
        Entity librarian = fakePlayer(helper, 5, 1, 5);
        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 3000; i++) {
            MerchantOffer offer = trade.getOffer(librarian, random);
            ItemEnchantments stored = offer == null ? ItemEnchantments.EMPTY
                    : offer.getResult().getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (stored.keySet().stream().anyMatch(holder -> holder.is(key))) {
                return true;
            }
        }
        return false;
    }

    /** Enchanting table / enchant_with_levels, enchant_randomly (chests, fishing), librarian books and the creative menu. */
    static void notObtainable(GameTestHelper helper) {
        Holder<Enchantment> veinMiner = enchantments(helper).getOrThrow(ModEnchantments.VEIN_MINER);
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        LootItemFunction randomly = EnchantRandomlyFunction.randomEnchantment().withEnchantment(veinMiner).build();
        LootContext context = new LootContext.Builder(new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST)).create(Optional.empty());
        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(veinMiner, 1));

        check(helper, offeredByTable(helper, pickaxe, ModEnchantments.VEIN_MINER), "Vein Miner is never offered for a pickaxe");
        ItemStack randomBook = randomly.apply(new ItemStack(Items.BOOK), context);
        check(helper, randomBook.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(veinMiner) > 0, "enchant_randomly did not give Vein Miner");
        check(helper, !FeatureToggles.isHidden(book), "An enabled enchanted book is hidden");
        check(helper, soldByLibrarian(helper, ModEnchantments.VEIN_MINER), "Librarians never sell Vein Miner");

        withDisabled(() -> {
            check(helper, !offeredByTable(helper, pickaxe, ModEnchantments.VEIN_MINER), "The enchanting table still offers a disabled enchantment");
            ItemStack disabledBook = randomly.apply(new ItemStack(Items.BOOK), context);
            check(helper, disabledBook.is(Items.BOOK), "enchant_randomly still gave a disabled enchantment: " + disabledBook);
            check(helper, !soldByLibrarian(helper, ModEnchantments.VEIN_MINER), "A librarian still sells a disabled enchantment");
            check(helper, soldByLibrarian(helper, Enchantments.EFFICIENCY), "Disabling Vein Miner stopped the librarians from selling Efficiency");
            check(helper, FeatureToggles.isHidden(book), "The book of a disabled enchantment is shown in the creative menu");
            check(helper, offeredByTable(helper, pickaxe, Enchantments.EFFICIENCY), "Disabling Vein Miner removed Efficiency too");
        }, ModEnchantments.VEIN_MINER);
        helper.succeed();
    }

    private static int tomesInEndCities(GameTestHelper helper, int chests) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.END_CITY_TREASURE);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        AtomicInteger tomes = new AtomicInteger();
        for (int i = 0; i < chests; i++) {
            table.getRandomItems(params, stack -> {
                if (stack.is(Ascension.TOME.get())) {
                    tomes.incrementAndGet();
                }
            });
        }
        return tomes.get();
    }

    /** A tome cannot raise a disabled enchantment; with ascensionTome = false no tome works or drops. */
    static void ascension(GameTestHelper helper) {
        var lookup = enchantments(helper);
        ItemStack veinPickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 3);
        ItemStack veinTome = Ascension.tome(lookup.getOrThrow(ModEnchantments.VEIN_MINER));
        ItemStack efficiencyPickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.EFFICIENCY, 5);
        ItemStack efficiencyTome = Ascension.tome(lookup.getOrThrow(Enchantments.EFFICIENCY));
        check(helper, !Ascension.apply(veinPickaxe, veinTome).isEmpty(), "The tome refused Vein Miner III");

        withDisabled(() -> {
            check(helper, Ascension.apply(veinPickaxe, veinTome).isEmpty(), "A tome raised a disabled enchantment");
            check(helper, FeatureToggles.isHidden(veinTome), "The tome of a disabled enchantment is shown in the creative menu");
            check(helper, Ascension.ascendable(helper.getLevel().registryAccess()).stream().noneMatch(holder -> holder.is(ModEnchantments.VEIN_MINER)),
                    "Loot can still give a tome for a disabled enchantment");
            check(helper, !Ascension.apply(efficiencyPickaxe, efficiencyTome).isEmpty(), "Disabling Vein Miner broke the other tomes");
        }, ModEnchantments.VEIN_MINER);

        ModConfigs.ASCENSION_TOME_ENABLED.set(false);
        try {
            check(helper, Ascension.apply(efficiencyPickaxe, efficiencyTome).isEmpty(), "A tome still works with ascensionTome = false");
            check(helper, FeatureToggles.isHidden(efficiencyTome), "Tomes are shown in the creative menu with ascensionTome = false");
            int tomes = tomesInEndCities(helper, 200);
            check(helper, tomes == 0, tomes + " tomes found in End City chests with ascensionTome = false");
        } finally {
            ModConfigs.ASCENSION_TOME_ENABLED.set(true);
        }
        check(helper, !Ascension.apply(efficiencyPickaxe, efficiencyTome).isEmpty(), "Tomes did not come back when enabled again");
        helper.succeed();
    }

    /**
     * The "hammers" startup switch (on by default): with hammers = true the hammer and core recipes and their recipe
     * advancements are loaded and the items are shown; with hammers = false they are all gone. Passes in both cases.
     */
    static void hammers(GameTestHelper helper) {
        check(helper, ResourceConditions.getConditionType(HammersEnchantments.id("hammers_enabled")) != null, "The hammers_enabled recipe condition is not registered");
        check(helper, ModConfigs.HAMMERS_ENABLED.getDefault(), "Hammers are disabled by default");
        boolean enabled = ModConfigs.hammersEnabled();
        var server = helper.getLevel().getServer();
        for (String name : new String[]{"diamond_hammer", "netherite_destructor_hammer", "destructor_core"}) {
            boolean recipe = server.getRecipeManager().byKey(HammersEnchantments.id(name)).isPresent();
            boolean advancement = server.getAdvancements().get(HammersEnchantments.id("recipes/tools/" + name)) != null;
            check(helper, recipe == enabled && advancement == enabled, "hammers = " + enabled + " but recipe " + name + " loaded = " + recipe + ", advancement = " + advancement);
        }
        check(helper, server.getRecipeManager().byKey(HammersEnchantments.id("repair")).isPresent(), "The hammer repair recipe is missing");
        check(helper, FeatureToggles.isHidden(new ItemStack(HammerItems.DIAMOND_HAMMER.get())) != enabled, "hammers = " + enabled + " but the hammers are " + (enabled ? "hidden" : "shown"));
        check(helper, FeatureToggles.isHidden(new ItemStack(HammerItems.IMPACT_CORE.get())) != enabled, "hammers = " + enabled + " but the cores are " + (enabled ? "hidden" : "shown"));
        HammersEnchantments.LOGGER.info("[GameTest] Startup switch hammers = {}: recipes, advancements and creative menu match", enabled);
        helper.succeed();
    }

    private ToggleTests() {
    }
}
