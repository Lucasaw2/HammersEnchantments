package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class MiningEvents {
    private MiningEvents() {
    }

    /** Runs last, after every other drop change (Auto Smelt, Crushing...), then moves the drops. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        AreaMining.gatherDrops(event);
    }
}
