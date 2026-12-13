package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.function.Supplier;

import static io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil.level;

/**
 * Shears enchantments.
 * In 1.21.1 a sheep drops its wool from code (there is no shearing loot table yet): Abundance and Rainbow change it
 * in {@code SheepMixin}, with the shears given by {@link #withTool}. NeoForge shears every sheep through
 * IShearable.onSheared (players, dispensers and modded shears), which {@code SheepMixin} wraps.
 * Area Shearing and Shepherd's Wisdom act when a player shears a sheep: the targeted sheep is still sheared by
 * Minecraft itself.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class ShearsEffects {
    private static final DyeColor[] COLORS = DyeColor.values();
    /** The shears of the sheep being sheared on this thread (empty when unknown). */
    private static final ThreadLocal<ItemStack> TOOL = ThreadLocal.withInitial(() -> ItemStack.EMPTY);

    private ShearsEffects() {
    }

    /** Runs `shear` with `tool` as the shears used, so that Abundance and Rainbow apply to the wool. */
    public static <T> T withTool(ItemStack tool, Supplier<T> shear) {
        ItemStack previous = TOOL.get();
        TOOL.set(tool);
        try {
            return shear.get();
        } finally {
            TOOL.set(previous);
        }
    }

    /** Abundance: the number of wool a sheep drops, plus 0 to N (N = level). */
    public static int woolCount(int count, RandomSource random) {
        int abundance = level(TOOL.get(), ModEnchantments.ABUNDANCE);
        return abundance > 0 ? count + random.nextInt(abundance + 1) : count;
    }

    /** Rainbow: every wool gets a random colour. */
    public static ItemLike woolItem(ItemLike wool, RandomSource random) {
        if (level(TOOL.get(), ModEnchantments.RAINBOW) <= 0) {
            return wool;
        }
        DyeColor color = COLORS[random.nextInt(COLORS.length)];
        return BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(color.getSerializedName() + "_wool"));
    }

    /** Shepherd's Wisdom gives XP for the sheep; Area Shearing also shears the sheep around it. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getTarget() instanceof Sheep sheep) || !sheep.readyForShearing()) {
            return;
        }
        ItemStack tool = event.getItemStack();
        if (!tool.canPerformAction(ItemAbilities.SHEARS_HARVEST)) {
            return;
        }
        int wisdom = level(tool, ModEnchantments.SHEPHERDS_WISDOM);
        int area = level(tool, ModEnchantments.AREA_SHEARING);
        if (wisdom == 0 && area == 0) {
            return;
        }
        Player player = event.getEntity();
        awardXp(level, sheep, wisdom);
        if (area > 0) {
            shearAround(level, player, sheep, tool, LivingEntity.getSlotForHand(event.getHand()), area, wisdom);
        }
    }

    /** Area Shearing: 2.5 blocks around the sheep at level I, 4.5 at level II; 1 durability per extra sheep. */
    static void shearAround(ServerLevel level, Player player, Sheep target, ItemStack tool, EquipmentSlot slot, int area, int wisdom) {
        double radius = area == 1 ? 2.5D : 4.5D;
        for (Sheep other : level.getEntitiesOfClass(Sheep.class, target.getBoundingBox().inflate(radius),
                sheep -> sheep != target && sheep.readyForShearing())) {
            if (tool.isEmpty()) {
                break; // the shears broke
            }
            other.onSheared(player, tool, level, other.blockPosition())
                    .forEach(drop -> other.spawnShearedDrop(level, other.blockPosition(), drop));
            other.gameEvent(GameEvent.SHEAR, player);
            awardXp(level, other, wisdom);
            tool.hurtAndBreak(1, player, slot);
        }
    }

    /** Shepherd's Wisdom: 1-2 XP at level I, 2-4 at level II. */
    private static void awardXp(ServerLevel level, Sheep sheep, int wisdom) {
        if (wisdom > 0) {
            ExperienceOrb.award(level, sheep.position(), wisdom + level.getRandom().nextInt(wisdom + 1));
        }
    }
}
