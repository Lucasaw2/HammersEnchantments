package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger.Feat;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/** The "Hammers & Enchantments" advancement tab (key L): every advancement loads and unlocks at the right moment. */
public final class AdvancementTests {
    static final List<String> HAMMER_ADVANCEMENTS = List.of(
            "first_hammer", "hammer_core", "destructor_hammer", "netherite_destructor_hammer", "construction_site");
    static final List<String> ENCHANTMENT_ADVANCEMENTS = List.of(
            "root", "new_enchantment", "treasure_enchantment", "last_stand_saved", "vampirism_heal", "ascension_tome",
            "double_ascension", "whole_vein", "timber", "all_enchantments");

    private AdvancementTests() {
    }

    static void init() {
        GameTests.add("advancements_load", AdvancementTests::load);
        GameTests.add("advancements_feats_need_the_right_amount", AdvancementTests::feats);
        GameTests.add("advancements_follow_the_inventory", AdvancementTests::inventory);
        GameTests.add("advancement_hammer_swing_of_125_blocks", AdvancementTests::hammerSwing);
        GameTests.add("advancement_tome_taken_from_an_anvil", AdvancementTests::anvilTome);
    }

    /** Taking a tome result out of a real anvil unlocks Beyond the Maximum (the hook in AnvilMenuMixin). */
    static void anvilTome(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AnvilMenu menu = new AnvilMenu(1, player.getInventory(),
                    ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
            menu.getSlot(AnvilMenu.INPUT_SLOT).set(enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.EFFICIENCY, 5));
            menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(Ascension.tome(helper.getLevel().registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY)));
            ItemStack result = menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
            check(helper, Ascension.count(result) == 1, "The anvil did not raise Efficiency with the tome");
            check(helper, !done(helper, player, "ascension_tome"), "Unlocked before taking the result");
            menu.getSlot(AnvilMenu.RESULT_SLOT).onTake(player, result);
            check(helper, done(helper, player, "ascension_tome"), "Taking the result should unlock Beyond the Maximum");
            helper.succeed();
        });
    }

    private static AdvancementHolder advancement(GameTestHelper helper, String name) {
        return helper.getLevel().getServer().getAdvancements().get(HammersEnchantments.id(name));
    }

    private static boolean done(GameTestHelper helper, ServerPlayer player, String name) {
        AdvancementHolder holder = advancement(helper, name);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /**
     * Runs `test` with a real survival player, removed afterwards: some NeoForge versions never give advancements to
     * fake players, and hammers and cores also unlock recipes, which are sent to the player.
     */
    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = survivalPlayer(helper);
        try {
            test.accept(player);
        } finally {
            leave(helper, player);
        }
    }

    /** Puts the stack in the inventory and reports it, like the game does when a player picks something up. */
    private static void give(ServerPlayer player, ItemStack stack) {
        player.getInventory().add(stack.copy());
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
    }

    /** All 15 advancements are parsed by the game; the hammer ones only exist while the hammers are on. */
    static void load(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (String name : ENCHANTMENT_ADVANCEMENTS) {
            if (advancement(helper, name) == null) {
                missing.add(name);
            }
        }
        boolean hammers = ModConfigs.hammersEnabled();
        for (String name : HAMMER_ADVANCEMENTS) {
            if ((advancement(helper, name) != null) != hammers) {
                missing.add(name + (hammers ? "" : " (should be hidden: hammers are off)"));
            }
        }
        check(helper, missing.isEmpty(), "Advancements not loaded as expected: " + missing);
        AdvancementHolder collector = advancement(helper, "all_enchantments");
        check(helper, collector.value().requirements().size() == 44, "Collector should count 44 enchantments, counts "
                + collector.value().requirements().size());
        helper.succeed();
    }

    /** Feats only count from their threshold: 125 blocks, 32 ores, 64 logs, 2 tomes. */
    static void feats(GameTestHelper helper) {
        withPlayer(helper, player -> feats(helper, player));
    }

    private static void feats(GameTestHelper helper, ServerPlayer player) {
        boolean hammers = ModConfigs.hammersEnabled();

        ModTriggers.feat(player, Feat.HAMMER_AREA, 124);
        ModTriggers.feat(player, Feat.VEIN_MINER, 31);
        ModTriggers.feat(player, Feat.LUMBERJACK, 63);
        check(helper, !done(helper, player, "construction_site"), "124 blocks should not be enough for Construction Site");
        check(helper, !done(helper, player, "whole_vein"), "31 ores should not be enough for Whole Vein");
        check(helper, !done(helper, player, "timber"), "63 logs should not be enough for Timber!");

        ModTriggers.feat(player, Feat.HAMMER_AREA, 125);
        ModTriggers.feat(player, Feat.VEIN_MINER, 32);
        ModTriggers.feat(player, Feat.LUMBERJACK, 64);
        check(helper, done(helper, player, "construction_site") == hammers, "125 blocks should unlock Construction Site");
        check(helper, done(helper, player, "whole_vein"), "32 ores should unlock Whole Vein");
        check(helper, done(helper, player, "timber"), "64 logs should unlock Timber!");

        check(helper, !done(helper, player, "last_stand_saved") && !done(helper, player, "vampirism_heal"), "Unlocked too early");
        ModTriggers.feat(player, Feat.LAST_STAND, 1);
        ModTriggers.feat(player, Feat.VAMPIRISM, 1);
        check(helper, done(helper, player, "last_stand_saved"), "Last Stand should unlock Saved by a Hair");
        check(helper, done(helper, player, "vampirism_heal"), "Vampirism should unlock Bloodthirst");

        ModTriggers.feat(player, Feat.ASCENSION_TOME, 1);
        check(helper, done(helper, player, "ascension_tome"), "A first tome should unlock Beyond the Maximum");
        check(helper, !done(helper, player, "double_ascension"), "One tome should not unlock Summit");
        ModTriggers.feat(player, Feat.ASCENSION_TOME, 2);
        check(helper, done(helper, player, "double_ascension"), "A second tome on the same item should unlock Summit");
        helper.succeed();
    }

    /** Item advancements: hammers, cores, any mod enchantment, treasure enchantments and the 44-enchantment collection. */
    static void inventory(GameTestHelper helper) {
        withPlayer(helper, player -> inventory(helper, player));
    }

    private static void inventory(GameTestHelper helper, ServerPlayer player) {
        give(player, new ItemStack(Items.IRON_SWORD));
        give(player, enchanted(helper, Items.DIAMOND_SWORD, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3));
        check(helper, !done(helper, player, "new_enchantment"), "A vanilla enchantment should not unlock New Horizons");

        give(player, enchanted(helper, Items.DIAMOND_PICKAXE, modEnchantment("vein_miner"), 1));
        check(helper, done(helper, player, "new_enchantment"), "Vein Miner on a pickaxe should unlock New Horizons");
        check(helper, !done(helper, player, "treasure_enchantment"), "Vein Miner is not a treasure enchantment");

        give(player, enchanted(helper, Items.ENCHANTED_BOOK, modEnchantment("nightwalker"), 1));
        check(helper, done(helper, player, "treasure_enchantment"), "A Nightwalker book should unlock Forgotten Treasure");

        List<ResourceKey<Enchantment>> all = EnchantmentGameTests.allKeys();
        for (int i = 0; i < all.size(); i++) {
            check(helper, !done(helper, player, "all_enchantments"), "Collector unlocked with only " + i + " enchantments");
            // Half of them on books, half on items: both count
            ItemStack stack = i % 2 == 0 ? new ItemStack(Items.ENCHANTED_BOOK) : new ItemStack(Items.STICK);
            enchant(helper, stack, all.get(i), 1);
            give(player, stack);
        }
        check(helper, done(helper, player, "all_enchantments"), "All 44 enchantments should unlock Collector");

        if (ModConfigs.hammersEnabled()) {
            check(helper, !done(helper, player, "first_hammer"), "First Strike unlocked without a hammer");
            give(player, new ItemStack(HammerItems.STONE_HAMMER.get()));
            check(helper, done(helper, player, "first_hammer"), "A stone hammer should unlock First Strike");
            give(player, new ItemStack(HammerItems.DESTRUCTOR_CORE.get()));
            check(helper, done(helper, player, "hammer_core"), "A core should unlock Beating Heart");
            give(player, new ItemStack(HammerItems.GOLD_FIVE_DESTROY_HAMMER.get()));
            check(helper, done(helper, player, "destructor_hammer"), "A gold destructor hammer should unlock Demolisher");
            check(helper, !done(helper, player, "netherite_destructor_hammer"), "Force of Nature needs the netherite one");
            give(player, new ItemStack(HammerItems.NETHERITE_FIVE_DESTROY_HAMMER.get()));
            check(helper, done(helper, player, "netherite_destructor_hammer"), "The netherite destructor should unlock Force of Nature");
        }
        helper.succeed();
    }

    /** A real swing of a destructor hammer on a 5x5x5 stone cube unlocks Construction Site (the hook in MiningHooks). */
    static void hammerSwing(GameTestHelper helper) {
        if (!ModConfigs.hammersEnabled()) {
            helper.succeed();
            return;
        }
        // A 7x7 wall, 5 deep: the 5x5 face of the hammer sits one block higher than the aimed block (Just Hammers shape),
        // so the whole 5x5x5 area must be solid stone.
        wall(helper, Blocks.STONE.defaultBlockState(), 7, 5);
        withPlayer(helper, player -> hammerSwing(helper, player));
    }

    private static void hammerSwing(GameTestHelper helper, ServerPlayer player) {
        lookAtCenter(helper, player, new ItemStack(HammerItems.NETHERITE_FIVE_DESTROY_HAMMER.get()));
        check(helper, !done(helper, player, "construction_site"), "Unlocked before mining");
        mineCenter(helper, player);
        int left = countBlocks(helper, Blocks.STONE, 7, 5);
        check(helper, left == 7 * 7 * 5 - 125, "Expected 125 blocks mined, " + (7 * 7 * 5 - left) + " were");
        check(helper, done(helper, player, "construction_site"), "125 blocks in one swing should unlock Construction Site");
        helper.succeed();
    }
}
