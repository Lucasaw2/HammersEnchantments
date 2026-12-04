package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Vein Miner: sneak + mine an ore to mine the whole connected vein.
 * <p>
 * Ores are detected in three ways so modded ores work too (e.g. a modded "tuff iron ore"):
 * <ol>
 *     <li>the common tag {@code #c:ores} that almost every mod fills,</li>
 *     <li>our own tag {@code #hammersenchantments:vein_mineable} (add anything with a datapack),</li>
 *     <li>the block id: anything named like {@code xxx_ore}, {@code ore_xxx} or {@code xxx_ore_yyy} (can be turned off).</li>
 * </ol>
 * Blocks sharing a {@code #c:ores/<material>} tag are mined together, so iron ore, deepslate iron ore
 * and a modded tuff iron ore in the same vein all come out.
 */
public final class VeinMiner {
    public static final TagKey<Block> VEIN_MINEABLE = TagKey.create(Registries.BLOCK, HammersEnchantments.id("vein_mineable"));
    public static final TagKey<Block> VEIN_BLACKLIST = TagKey.create(Registries.BLOCK, HammersEnchantments.id("vein_miner_blacklist"));
    private static final Pattern ORE_NAME = Pattern.compile("(^|_)ores?($|_)");
    private static final int MAX_DISTANCE = 16;

    private VeinMiner() {
    }

    public static int maxBlocks(int level) {
        return ModConfigs.getInt(ModConfigs.VEIN_MINER_BASE_BLOCKS) << Math.max(0, level - 1);
    }

    public static boolean isOre(BlockState state) {
        if (state.isAir() || state.is(VEIN_BLACKLIST)) {
            return false;
        }
        if (state.is(ConventionalBlockTags.ORES) || state.is(VEIN_MINEABLE)) {
            return true;
        }
        return ModConfigs.get(ModConfigs.VEIN_MINER_NAME_DETECTION)
                && ORE_NAME.matcher(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath()).find();
    }

    /** Same vein = same block, or same ore material tag (#c:ores/iron, #c:ores/gold...). */
    public static Predicate<BlockState> sameVein(BlockState origin) {
        Block block = origin.getBlock();
        List<TagKey<Block>> materials = block.builtInRegistryHolder().tags()
                .filter(tag -> tag.location().getNamespace().equals("c") && tag.location().getPath().startsWith("ores/"))
                .toList();
        return state -> state.is(block) || materials.stream().anyMatch(state::is);
    }

    /** Connected vein (diagonals included), closest first, without the origin. */
    public static List<BlockPos> findVein(BlockGetter level, BlockPos origin, BlockState originState, ItemStack tool, int max) {
        Predicate<BlockState> sameVein = sameVein(originState);
        return search(level, origin, max, (pos, state) -> sameVein.test(state) && tool.isCorrectToolForDrops(state), false);
    }

    /** Breadth-first search over the 26 neighbours. Shared with the Lumberjack. */
    static List<BlockPos> search(BlockGetter level, BlockPos origin, int max, BlockMatcher matcher, boolean onlyUpwards) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && found.size() < max) {
            BlockPos current = queue.poll();
            for (BlockPos next : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                if (found.size() >= max) {
                    break;
                }
                if (seen.contains(next) || next.distManhattan(origin) > MAX_DISTANCE || (onlyUpwards && next.getY() < origin.getY())) {
                    continue;
                }
                BlockPos immutable = next.immutable();
                seen.add(immutable);
                if (matcher.matches(immutable, level.getBlockState(immutable))) {
                    found.add(immutable);
                    queue.add(immutable);
                }
            }
        }
        return found;
    }

    @FunctionalInterface
    interface BlockMatcher {
        boolean matches(BlockPos pos, BlockState state);
    }
}
