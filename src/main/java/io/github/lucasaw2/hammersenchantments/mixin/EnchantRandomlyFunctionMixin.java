package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/** Disabled enchantments are never picked by "enchant_randomly": chest loot and fishing (librarian books: see EnchantBookForEmeraldsMixin). */
@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyFunctionMixin {
    @ModifyVariable(method = "run", at = @At("STORE"))
    private List<Holder<Enchantment>> hammersenchantments$skipDisabled(List<Holder<Enchantment>> candidates) {
        return candidates.stream().filter(ModEnchantments::isEnabled).toList();
    }
}
