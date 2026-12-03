package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicInteger;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

public final class AscensionTests {
    static void init() {
        GameTests.add("ascension_tome_raises_above_max", AscensionTests::raisesAboveMax);
        GameTests.add("ascension_tome_blacklist", AscensionTests::blacklist);
        GameTests.add("anvil_keeps_ascended_levels", AscensionTests::keepsLevels);
        GameTests.add("ascension_tomes_in_end_cities", AscensionTests::loot);
    }

    /** Puts both items in a real anvil (same code as the anvil screen) and returns what it offers. */
    private static ItemStack anvil(ServerPlayer player, ItemStack left, ItemStack right) {
        AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(left.copy());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(right.copy());
        return menu.getSlot(AnvilMenu.RESULT_SLOT).getItem().copy();
    }

    private static ItemStack tome(GameTestHelper helper, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key) {
        return Ascension.tome(helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(key));
    }

    private static int level(GameTestHelper helper, ItemStack stack, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key) {
        return stack.getEnchantments().getLevel(helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(key));
    }

    /** Efficiency V -> VI -> VII, then a third tome is refused (max 2 per item). Also works below the max. */
    static void raisesAboveMax(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.EFFICIENCY, 5);
        enchant(helper, pickaxe, Enchantments.UNBREAKING, 2);

        ItemStack once = anvil(player, pickaxe, tome(helper, Enchantments.EFFICIENCY));
        check(helper, level(helper, once, Enchantments.EFFICIENCY) == 6 && Ascension.count(once) == 1, "First tome: Efficiency " + level(helper, once, Enchantments.EFFICIENCY));

        ItemStack twice = anvil(player, once, tome(helper, Enchantments.UNBREAKING));
        check(helper, level(helper, twice, Enchantments.UNBREAKING) == 3 && Ascension.count(twice) == 2, "Second tome (below max): Unbreaking " + level(helper, twice, Enchantments.UNBREAKING));
        check(helper, level(helper, twice, Enchantments.EFFICIENCY) == 6, "The second tome changed another enchantment");

        ItemStack third = anvil(player, twice, tome(helper, Enchantments.EFFICIENCY));
        check(helper, third.isEmpty(), "A third tome was accepted");

        ItemStack missing = anvil(player, new ItemStack(Items.DIAMOND_PICKAXE), tome(helper, Enchantments.EFFICIENCY));
        check(helper, missing.isEmpty(), "A tome added an enchantment the item did not have");
        helper.succeed();
    }

    static void blacklist(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack chest = enchanted(helper, Items.DIAMOND_CHESTPLATE, Enchantments.PROTECTION, 4);
        check(helper, anvil(player, chest, tome(helper, Enchantments.PROTECTION)).isEmpty(), "Protection was raised");
        ItemStack mending = enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.MENDING, 1);
        check(helper, anvil(player, mending, tome(helper, Enchantments.MENDING)).isEmpty(), "Mending (single level) was raised");
        helper.succeed();
    }

    /** Vanilla would clamp Efficiency VI back to V when an Efficiency V book is added; we keep VI. */
    static void keepsLevels(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.EFFICIENCY, 5);
        ItemStack ascended = anvil(player, pickaxe, tome(helper, Enchantments.EFFICIENCY));
        var efficiency = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY);
        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(efficiency, 5));

        ItemStack result = anvil(player, ascended, book);
        check(helper, !result.isEmpty(), "The anvil refused to combine the ascended pickaxe with a book");
        check(helper, level(helper, result, Enchantments.EFFICIENCY) == 6, "The anvil downgraded the ascended enchantment to " + level(helper, result, Enchantments.EFFICIENCY));
        helper.succeed();
    }

    static void loot(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.END_CITY_TREASURE);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        AtomicInteger tomes = new AtomicInteger();
        for (int i = 0; i < 300; i++) {
            table.getRandomItems(params, stack -> {
                if (stack.is(Ascension.TOME.get()) && Ascension.target(stack) != null) {
                    tomes.incrementAndGet();
                }
            });
        }
        HammersEnchantments.LOGGER.info("[GameTest] Ascension Tomes in 300 End City chests: {} (expected ~18)", tomes.get());
        check(helper, tomes.get() >= 3 && tomes.get() <= 45, "Ascension Tomes in 300 End City chests: " + tomes.get());
        helper.succeed();
    }

    private AscensionTests() {
    }
}
