package io.github.lucasaw2.hammersenchantments.mixin;

import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

/** Lets the loot modifiers tell the main loot table apart from the tables it includes. */
@Mixin(LootContext.class)
public interface LootContextAccessor {
    @Accessor("visitedElements")
    Set<LootContext.VisitedEntry<?>> hammersenchantments$visitedElements();
}
