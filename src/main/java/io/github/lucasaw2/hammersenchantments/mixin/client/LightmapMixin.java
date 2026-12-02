package io.github.lucasaw2.hammersenchantments.mixin.client;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nightwalker: a mild brightening of dark places (about a third of a Night Vision potion). */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapMixin {
    private static final float NIGHTWALKER_INTENSITY = 0.35F;

    @Inject(method = "extract", at = @At("TAIL"))
    private void hammersenchantments$nightwalker(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!renderState.needsUpdate || minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (EnchantUtil.level(minecraft.player, EquipmentSlot.HEAD, ModEnchantments.NIGHTWALKER) <= 0) {
            return;
        }
        if (ModConfigs.get(ModConfigs.NIGHTWALKER_DISABLED_IN_HARDCORE) && minecraft.level.getLevelData().isHardcore()) {
            return;
        }
        renderState.nightVisionEffectIntensity = Math.max(renderState.nightVisionEffectIntensity, NIGHTWALKER_INTENSITY);
    }
}
