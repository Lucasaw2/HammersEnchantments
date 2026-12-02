package io.github.lucasaw2.hammersenchantments.hammer;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface HammerTags {
    TagKey<Block> HAMMER_NO_SMASHY = TagKey.create(Registries.BLOCK, HammersEnchantments.id("hammer_no_smashy"));
    TagKey<Item> HAMMERS = TagKey.create(Registries.ITEM, HammersEnchantments.id("hammer"));
}
