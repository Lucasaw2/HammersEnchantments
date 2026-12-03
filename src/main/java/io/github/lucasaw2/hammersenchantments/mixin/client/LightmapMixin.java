package io.github.lucasaw2.hammersenchantments.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Nightwalker: a mild brightening of dark places (about a third of a Night Vision potion).
 * The lightmap only brightens when the player "has Night Vision": the helmet makes that check pass,
 * then the brightness is at least {@link #NIGHTWALKER_INTENSITY}.
 */
@Mixin(LightTexture.class)
public abstract class LightmapMixin {
    private static final float NIGHTWALKER_INTENSITY = 0.35F;

    private static boolean hammersenchantments$nightwalker() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return false;
        }
        if (EnchantUtil.level(minecraft.player, EquipmentSlot.HEAD, ModEnchantments.NIGHTWALKER) <= 0) {
            return false;
        }
        return !(ModConfigs.get(ModConfigs.NIGHTWALKER_DISABLED_IN_HARDCORE) && minecraft.level.getLevelData().isHardcore());
    }

    @WrapOperation(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 0))
    private boolean hammersenchantments$hasNightVision(LocalPlayer player, Holder<MobEffect> effect, Operation<Boolean> original) {
        return original.call(player, effect) || (effect.is(MobEffects.NIGHT_VISION) && hammersenchantments$nightwalker());
    }

    @WrapOperation(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
    private float hammersenchantments$nightVisionScale(LivingEntity entity, float partialTicks, Operation<Float> original) {
        if (!hammersenchantments$nightwalker()) {
            return original.call(entity, partialTicks);
        }
        if (!entity.hasEffect(MobEffects.NIGHT_VISION)) {
            return NIGHTWALKER_INTENSITY; // only the helmet: the real scale would crash without the effect
        }
        return Math.max(original.call(entity, partialTicks), NIGHTWALKER_INTENSITY);
    }
}
