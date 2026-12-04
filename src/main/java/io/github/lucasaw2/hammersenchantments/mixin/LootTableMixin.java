package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.hammersenchantments.enchantment.loot.ModLootModifiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * The global loot modifiers of the mod, applied where NeoForge applies its own: to the drops of the loot table rolled
 * by every non-"raw" getRandomItems method (block drops, chests, mob drops, fishing...). Tables included by another
 * table are rolled with getRandomItemsRaw and are not modified, like on NeoForge.
 */
@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @Shadow
    @Final
    private Optional<ResourceLocation> randomSequence;

    @Shadow
    public abstract void getRandomItemsRaw(LootContext context, Consumer<ItemStack> output);

    /** getRandomItems(LootParams, long seed, Consumer) and getRandomItems(LootContext, Consumer). */
    @WrapOperation(method = {
            "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V",
            "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"))
    private void hammersenchantments$modifyLoot(LootTable table, LootContext context, Consumer<ItemStack> output, Operation<Void> original) {
        ModLootModifiers.generate(table, context, output, (rollContext, rollOutput) -> original.call(table, rollContext, rollOutput));
    }

    /** getRandomItems(LootParams, Consumer): builds the context exactly like getRandomItemsRaw(LootParams, Consumer). */
    @WrapOperation(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootParams;Ljava/util/function/Consumer;)V"))
    private void hammersenchantments$modifyLootFromParams(LootTable table, LootParams params, Consumer<ItemStack> output, Operation<Void> original) {
        LootContext context = new LootContext.Builder(params).create(this.randomSequence);
        ModLootModifiers.generate(table, context, output, this::getRandomItemsRaw);
    }
}
