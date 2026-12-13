package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.platform.event.PlayerInteractEvent;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.ArrayList;
import java.util.List;

import static io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil.level;

/**
 * Shears enchantments.
 * Abundance and Rainbow change the wool of the sheep shearing loot table (see {@link #modifyWool}), so they also work
 * with shears in a dispenser. Area Shearing and Shepherd's Wisdom act when a player shears a sheep: the targeted
 * sheep is still sheared by Minecraft itself.
 */
public final class ShearsEffects {
    /** Vanilla and modded shears (#c:tools/shear). */
    public static final TagKey<Item> SHEARS = TagKey.create(Registries.ITEM, HammersEnchantments.id("enchantable/shears"));
    private static final DyeColor[] COLORS = DyeColor.values();

    private ShearsEffects() {
    }

    /**
     * Abundance: 0 to N more wool (N = level). Rainbow: every wool gets a random colour.
     * Returns the new loot (the same list when nothing changes).
     */
    public static List<ItemStack> modifyWool(List<ItemStack> loot, DataComponentGetter tool, RandomSource random) {
        int abundance = level(tool, ModEnchantments.ABUNDANCE);
        if (abundance > 0) {
            int extra = random.nextInt(abundance + 1);
            if (extra > 0) {
                loot.stream().filter(stack -> stack.is(ItemTags.WOOL)).findFirst()
                        .ifPresent(wool -> loot.add(wool.copyWithCount(extra)));
            }
        }
        if (level(tool, ModEnchantments.RAINBOW) <= 0) {
            return loot;
        }
        List<ItemStack> colored = new ArrayList<>();
        for (ItemStack stack : loot) {
            if (stack.is(ItemTags.WOOL)) {
                for (int i = 0; i < stack.getCount(); i++) {
                    colored.add(randomWool(random));
                }
            } else {
                colored.add(stack);
            }
        }
        return colored;
    }

    private static ItemStack randomWool(RandomSource random) {
        DyeColor color = COLORS[random.nextInt(COLORS.length)];
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(color.getSerializedName() + "_wool")));
    }

    /** Shepherd's Wisdom gives XP for the sheep; Area Shearing also shears the sheep around it. */
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getTarget() instanceof Sheep sheep) || !sheep.readyForShearing()) {
            return;
        }
        ItemStack tool = event.getItemStack();
        if (!tool.is(SHEARS)) {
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
            shearAround(level, player, sheep, tool, event.getHand().asEquipmentSlot(), area, wisdom);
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
            other.shear(level, SoundSource.PLAYERS, tool);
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
