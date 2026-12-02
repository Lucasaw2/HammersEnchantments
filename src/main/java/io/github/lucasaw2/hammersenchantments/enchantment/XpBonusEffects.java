package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Vanilla tweak: Fortune gives more XP from blocks that already give XP (ores...), and Looting gives more XP
 * from mobs. +15 % per level by default (config "fortuneLootingXpBonus", 0 disables it).
 * Done in Java so the vanilla enchantment files are not replaced.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class XpBonusEffects {
    private XpBonusEffects() {
    }

    /** Runs before Auto Smelt adds the smelting XP, so only the block's own XP is boosted. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBlockDrops(BlockDropsEvent event) {
        int fortune = EnchantUtil.level(event.getTool(), Enchantments.FORTUNE);
        if (fortune > 0 && event.getDroppedExperience() > 0) {
            event.setDroppedExperience(boost(event.getDroppedExperience(), fortune, event.getLevel().getRandom()));
        }
    }

    @SubscribeEvent
    public static void onMobXp(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null || event.getDroppedExperience() <= 0) {
            return;
        }
        int looting = EnchantUtil.level(player.getMainHandItem(), Enchantments.LOOTING);
        if (looting > 0) {
            event.setDroppedExperience(boost(event.getDroppedExperience(), looting, player.getRandom()));
        }
    }

    /** xp * (1 + bonus * level), the fraction becomes a chance of one more point. */
    static int boost(int xp, int level, RandomSource random) {
        double exact = xp * (1.0D + ModConfigs.get(ModConfigs.FORTUNE_LOOTING_XP_BONUS) * level);
        int whole = Mth.floor(exact);
        return random.nextDouble() < exact - whole ? whole + 1 : whole;
    }
}
