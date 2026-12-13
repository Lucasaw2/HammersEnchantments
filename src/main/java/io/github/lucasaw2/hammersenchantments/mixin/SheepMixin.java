package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.IShearable;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Abundance and Rainbow on the wool of a sheared sheep (1.21.1 has no shearing loot table).
 * NeoForge shears every sheep through IShearable.onSheared, which gets the shears: it is wrapped here so that
 * {@link ShearsEffects} knows them while vanilla's Sheep.shear drops the wool.
 */
@Mixin(Sheep.class)
public abstract class SheepMixin implements IShearable {
    /** Same as IShearable's default onSheared, with the shears known while the wool drops. */
    @Override
    @SuppressWarnings("deprecation") // Sheep.shear: NeoForge expects this call here
    public List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        Sheep sheep = (Sheep) (Object) this;
        if (level.isClientSide) {
            return List.of();
        }
        Collection<ItemEntity> previous = sheep.captureDrops(new ArrayList<>());
        ShearsEffects.withTool(item, () -> {
            sheep.shear(player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS);
            return null;
        });
        return sheep.captureDrops(previous).stream().map(ItemEntity::getItem).toList();
    }

    @ModifyVariable(method = "shear", at = @At("STORE"), ordinal = 0)
    private int hammersenchantments$abundance(int count) {
        return ShearsEffects.woolCount(count, ((Sheep) (Object) this).getRandom());
    }

    @ModifyArg(method = "shear", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Sheep;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;I)Lnet/minecraft/world/entity/item/ItemEntity;"),
            index = 0)
    private ItemLike hammersenchantments$rainbow(ItemLike wool) {
        return ShearsEffects.woolItem(wool, ((Sheep) (Object) this).getRandom());
    }
}
