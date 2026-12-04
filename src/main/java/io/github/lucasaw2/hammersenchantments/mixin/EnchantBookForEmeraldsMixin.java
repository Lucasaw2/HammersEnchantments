package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/**
 * Librarians never sell a book of a disabled enchantment. In 1.21.1 the librarian trade picks a random enchantment
 * of a tag by itself (it does not use "enchant_randomly" like on 26.3). Same random pick as vanilla, among the
 * enabled enchantments only.
 */
@Mixin(VillagerTrades.EnchantBookForEmeralds.class)
public abstract class EnchantBookForEmeraldsMixin {
    @Redirect(method = "getOffer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/Registry;getRandomElementOf(Lnet/minecraft/tags/TagKey;Lnet/minecraft/util/RandomSource;)Ljava/util/Optional;"))
    private Optional<Holder<Enchantment>> hammersenchantments$skipDisabled(Registry<Enchantment> registry, TagKey<Enchantment> tag, RandomSource random) {
        return registry.getTag(tag).flatMap(enchantments -> Util.getRandomSafe(enchantments.stream().filter(ModEnchantments::isEnabled).toList(), random));
    }
}
