package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.platform.event.BlockDropsEvent;

public final class MiningEvents {
    private MiningEvents() {
    }

    /** Runs last, after every other drop change (Auto Smelt, Crushing...), then moves the drops. */
    public static void onBlockDrops(BlockDropsEvent event) {
        AreaMining.gatherDrops(event);
    }
}
