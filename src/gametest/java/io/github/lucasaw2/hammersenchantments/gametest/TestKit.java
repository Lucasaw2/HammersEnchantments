package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;

/** Small helpers shared by all GameTests. Coordinates are relative to the 11x11x11 test arena. */
public final class TestKit {
    /** Centre of the target wall. The player stands 4 blocks north of it, looking south. */
    public static final BlockPos CENTER = new BlockPos(5, 4, 6);

    private static final Field ORB_COUNT;

    static {
        try {
            ORB_COUNT = ExperienceOrb.class.getDeclaredField("count");
            ORB_COUNT.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    private TestKit() {
    }

    /** Fills a cube of side `size` and `depth` blocks deep (towards +z) around CENTER. */
    public static void wall(GameTestHelper helper, BlockState state, int size, int depth) {
        int half = size / 2;
        for (int x = -half; x <= half; x++) {
            for (int y = -half; y <= half; y++) {
                for (int z = 0; z < depth; z++) {
                    helper.setBlock(CENTER.offset(x, y, z), state);
                }
            }
        }
    }

    public static int countBlocks(GameTestHelper helper, Block block, int size, int depth) {
        int half = size / 2;
        int found = 0;
        for (int x = -half; x <= half; x++) {
            for (int y = -half; y <= half; y++) {
                for (int z = 0; z < depth; z++) {
                    if (helper.getBlockState(CENTER.offset(x, y, z)).is(block)) {
                        found++;
                    }
                }
            }
        }
        return found;
    }

    /** A survival player holding `tool`, standing north of CENTER and looking straight at it. */
    public static ServerPlayer playerLookingAtCenter(GameTestHelper helper, ItemStack tool) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        Vec3 target = Vec3.atCenterOf(helper.absolutePos(CENTER));
        double feetY = target.y - player.getEyeHeight();
        player.setPos(target.x, feetY, target.z - 4.0D);
        player.setYRot(0F);   // 0 = looking south (+z)
        player.setXRot(0F);
        player.setYHeadRot(0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        return player;
    }

    /** Mines CENTER exactly like a real player would (same server code path as a left click). */
    public static boolean mineCenter(GameTestHelper helper, ServerPlayer player) {
        return player.gameMode.destroyBlock(helper.absolutePos(CENTER));
    }

    public static int totalXp(GameTestHelper helper) {
        int total = 0;
        for (ExperienceOrb orb : helper.getEntities(EntityTypes.EXPERIENCE_ORB)) {
            try {
                total += orb.getValue() * ORB_COUNT.getInt(orb);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    public static int countDrops(GameTestHelper helper, Item item) {
        int total = 0;
        for (ItemEntity entity : helper.getEntities(EntityTypes.ITEM)) {
            if (entity.getItem().is(item)) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    public static void enchant(GameTestHelper helper, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        stack.enchant(holder, level);
    }

    public static ResourceKey<Enchantment> modEnchantment(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, HammersEnchantments.id(name));
    }

    public static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw helper.assertionException(Component.literal(message));
        }
    }
}
