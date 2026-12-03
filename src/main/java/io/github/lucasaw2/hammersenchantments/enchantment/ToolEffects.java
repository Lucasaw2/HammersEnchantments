package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.mining.AreaMining;
import io.github.lucasaw2.hammersenchantments.mining.VeinMiner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

import static io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil.level;

/**
 * Tool and movement enchantments that need Java:
 * Auto Smelt, Crushing, Disposal, Replenish, Endurance (streak tracking), Magnetism,
 * Quickdraw, Wall Grip, Glider.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class ToolEffects {
    /** Items that Auto Smelt never smelts (empty by default, fill it with a datapack). */
    public static final TagKey<Item> AUTO_SMELT_BLACKLIST = TagKey.create(Registries.ITEM, HammersEnchantments.id("auto_smelt_blacklist"));
    /** Junk that Disposal deletes when it comes from the blocks around the targeted one. */
    public static final TagKey<Item> HAMMER_DISPOSABLE = TagKey.create(Registries.ITEM, HammersEnchantments.id("hammer_disposable"));

    private static final int STREAK_WINDOW = 100; // 5 s between two blocks of a streak
    private static final int MAX_STREAK = 20;

    private ToolEffects() {
    }

    // ------------------------------------------------------------------ Drops

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        ItemStack tool = event.getTool();
        if (tool.isEmpty()) {
            return;
        }
        ServerLevel level = event.getLevel();

        if (level(tool, ModEnchantments.CRUSHING) > 0) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                Item crushed = Crushing.result(stack.getItem());
                if (crushed != null) {
                    drop.setItem(new ItemStack(crushed, stack.getCount()));
                }
            }
        }

        if (level(tool, ModEnchantments.AUTO_SMELT) > 0 && isAutoSmeltEnabled(event.getBreaker())) {
            autoSmelt(event, level);
        }

        if (level(tool, ModEnchantments.DISPOSAL) > 0 && event.getBreaker() instanceof Player player) {
            AreaMining.Context context = AreaMining.current(player);
            if (context != null && context.kind() == AreaMining.Kind.HAMMER && !event.getPos().equals(context.origin())) {
                event.getDrops().removeIf(drop -> drop.getItem().is(HAMMER_DISPOSABLE));
            }
        }

        if (level(tool, ModEnchantments.REPLENISH) > 0 && event.getBreaker() instanceof Player player) {
            replenish(event, level, player);
        }
    }

    /** False when the player turned Auto Smelt off with its key. */
    public static boolean isAutoSmeltEnabled(@org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity breaker) {
        return !(breaker instanceof Player player && player.getData(ModAttachments.AUTO_SMELT_DISABLED));
    }

    /** Called when the player presses the toggle key: flips the setting and tells the player. */
    public static void toggleAutoSmelt(ServerPlayer player) {
        boolean disabled = !player.getData(ModAttachments.AUTO_SMELT_DISABLED);
        player.setData(ModAttachments.AUTO_SMELT_DISABLED, disabled);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                disabled ? "hammersenchantments.message.auto_smelt_off" : "hammersenchantments.message.auto_smelt_on"), true);
    }

    /**
     * Auto Smelt: smelts the drops like a furnace. The furnace XP is only given when the mined block is an ore
     * (same detection as Vein Miner, so modded ores count): smelting cobblestone, sand or logs gives no XP.
     */
    private static void autoSmelt(BlockDropsEvent event, ServerLevel level) {
        boolean givesXp = VeinMiner.isOre(event.getState());
        float xp = 0;
        boolean smelted = false;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.is(AUTO_SMELT_BLACKLIST)) {
                continue;
            }
            SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
            if (recipe.isEmpty()) {
                continue;
            }
            ItemStack result = recipe.get().value().assemble(input, level.registryAccess());
            if (result.isEmpty()) {
                continue;
            }
            drop.setItem(result.copyWithCount(result.getCount() * stack.getCount()));
            xp += recipe.get().value().getExperience() * stack.getCount();
            smelted = true;
        }

        if (smelted && givesXp) {
            // Same rounding as the furnace: whole part + a chance for the fraction
            int whole = Mth.floor(xp);
            if (level.getRandom().nextFloat() < xp - whole) {
                whole++;
            }
            event.setDroppedExperience(event.getDroppedExperience() + whole);
        }
    }

    /** Replenish: replants the crop with one of its own seeds (or one from the inventory). */
    private static void replenish(BlockDropsEvent event, ServerLevel level, Player player) {
        BlockState state = event.getState();
        Block block = state.getBlock();
        BlockState replanted;
        if (block instanceof CropBlock crop && crop.isMaxAge(state)) {
            replanted = crop.getStateForAge(0);
        } else if (block instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE) {
            replanted = block.defaultBlockState();
        } else {
            return;
        }

        BlockPos pos = event.getPos();
        Item seed = block.getCloneItemStack(level, pos, state).getItem();
        if (!takeSeed(event.getDrops(), seed) && !takeSeedFromInventory(player, seed)) {
            return;
        }
        if (replanted.canSurvive(level, pos) && level.getBlockState(pos).isAir()) {
            level.setBlockAndUpdate(pos, replanted);
        }
    }

    private static boolean takeSeed(List<ItemEntity> drops, Item seed) {
        for (ItemEntity drop : drops) {
            if (drop.getItem().is(seed)) {
                drop.getItem().shrink(1);
                if (drop.getItem().isEmpty()) {
                    drops.remove(drop);
                }
                return true;
            }
        }
        return false;
    }

    private static boolean takeSeedFromInventory(Player player, Item seed) {
        if (player.isCreative()) {
            return true;
        }
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(seed)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ Endurance

    /** Tracks how many times in a row the player mined the same kind of block. */
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        ModAttachments.State state = player.getData(ModAttachments.STATE);
        long now = player.level().getGameTime();
        Block block = event.getState().getBlock();
        if (block == state.lastMinedBlock && now - state.lastMinedTick <= STREAK_WINDOW) {
            state.miningStreak = Math.min(MAX_STREAK, state.miningStreak + 1);
        } else {
            state.miningStreak = 1;
        }
        state.lastMinedBlock = block;
        state.lastMinedTick = now;
    }

    /**
     * Called by the durability mixin: Endurance cancels some durability loss, more and more as the streak grows
     * (up to 15 / 30 / 45 % after 20 blocks of the same kind). Stacks with Unbreaking.
     */
    public static int applyEndurance(ItemStack stack, int amount, Player player) {
        int endurance = level(stack, ModEnchantments.ENDURANCE);
        if (endurance <= 0 || amount <= 0) {
            return amount;
        }
        ModAttachments.State state = player.getData(ModAttachments.STATE);
        if (player.level().getGameTime() - state.lastMinedTick > STREAK_WINDOW) {
            return amount;
        }
        float chance = 0.15F * endurance * Math.min(state.miningStreak, MAX_STREAK) / MAX_STREAK;
        int kept = amount;
        for (int i = 0; i < amount; i++) {
            if (player.getRandom().nextFloat() < chance) {
                kept--;
            }
        }
        return kept;
    }

    // ------------------------------------------------------------------ Per-tick effects

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        magnetism(event.getEntity());
    }

    /** After the vanilla movement of this tick, so nothing overrides the change before the next move. */
    @SubscribeEvent
    public static void onPlayerTickEnd(PlayerTickEvent.Post event) {
        movement(event.getEntity());
    }

    /** True when the player is in contact with a solid block on a side (not only when pushing into it). */
    private static boolean touchesWall(Player player) {
        if (player.horizontalCollision) {
            return true;
        }
        var box = player.getBoundingBox();
        var sides = new net.minecraft.world.phys.AABB(box.minX - 0.05D, box.minY + 0.1D, box.minZ - 0.05D, box.maxX + 0.05D, box.maxY - 0.1D, box.maxZ + 0.05D);
        return !player.level().noCollision(player, sides);
    }

    /**
     * Magnetism: items on the ground fly smoothly towards the player (3 / 5 / 7 blocks).
     * Runs on the server and on the player's own client, like XP orbs, so the movement is smooth.
     */
    public static void magnetism(Player player) {
        int magnetism = EnchantUtil.handLevel(player, ModEnchantments.MAGNETISM);
        if (magnetism <= 0 || player.isSpectator() || (player.level().isClientSide() && !player.isLocalPlayer())) {
            return;
        }
        double radius = 1.0D + 2.0D * magnetism;
        Vec3 target = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        List<ItemEntity> items = new ArrayList<>(player.level().getEntitiesOfClass(ItemEntity.class, new AABB(target, target).inflate(radius)));
        for (ItemEntity item : items) {
            // Leave alone what the player just threw away
            if (item.getOwner() == player && item.hasPickUpDelay()) {
                continue;
            }
            Vec3 toPlayer = target.subtract(item.position());
            double distance = toPlayer.length();
            if (distance < 0.5D || distance > radius) {
                continue;
            }
            double speed = Math.min(0.45D, 0.12D + 0.06D * magnetism);
            Vec3 wanted = toPlayer.normalize().scale(speed);
            Vec3 motion = item.getDeltaMovement().scale(0.6D).add(wanted.scale(0.4D));
            item.setDeltaMovement(motion);
            item.hasImpulse = true;
        }
    }

    /** Wall Grip and Glider change the player's own movement, which is computed on their client. */
    private static void movement(Player player) {
        Vec3 motion = player.getDeltaMovement();

        int wallGrip = level(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET), ModEnchantments.WALL_GRIP);
        if (wallGrip > 0 && !player.onGround() && touchesWall(player) && !player.isShiftKeyDown()
                && !player.isFallFlying() && !player.getAbilities().flying && motion.y < 0) {
            double maxFall = wallGrip >= 2 ? 0.06D : 0.15D;
            if (motion.y < -maxFall) {
                player.setDeltaMovement(motion.x, -maxFall, motion.z);
            }
            player.resetFallDistance();
            return;
        }

        int glider = level(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), ModEnchantments.GLIDER);
        if (glider > 0 && player.isFallFlying() && motion.y < 0) {
            player.setDeltaMovement(motion.x, Math.min(0.0D, motion.y + 0.006D * glider), motion.z);
        }
    }

    /** Quickdraw: the bow draws 25 % / 50 % faster (both sides, so the animation matches). */
    @SubscribeEvent
    public static void onUseTick(LivingEntityUseItemEvent.Tick event) {
        ItemStack stack = event.getItem();
        if (!(stack.getItem() instanceof BowItem)) {
            return;
        }
        int quickdraw = level(stack, ModEnchantments.QUICKDRAW);
        if (quickdraw <= 0) {
            return;
        }
        int every = quickdraw >= 2 ? 2 : 4;
        if (event.getEntity().tickCount % every == 0 && event.getDuration() > 1) {
            event.setDuration(event.getDuration() - 1);
        }
    }
}
