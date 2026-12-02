package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Surefooted: cobwebs slow you down less (honey is handled in the enchantment JSON). */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyVariable(method = "makeStuckInBlock", at = @At("HEAD"), argsOnly = true)
    private Vec3 hammersenchantments$surefooted(Vec3 multiplier, BlockState state, Vec3 originalMultiplier) {
        if ((Object) this instanceof LivingEntity living && state.is(Blocks.COBWEB)) {
            int surefooted = EnchantUtil.level(living, EquipmentSlot.FEET, ModEnchantments.SUREFOOTED);
            if (surefooted > 0) {
                double keep = 0.3D * surefooted; // 30 % / 60 % closer to normal speed
                return multiplier.add(new Vec3(1.0D, 1.0D, 1.0D).subtract(multiplier).scale(keep));
            }
        }
        return multiplier;
    }
}
