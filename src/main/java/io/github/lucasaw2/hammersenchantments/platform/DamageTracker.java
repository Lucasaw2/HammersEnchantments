package io.github.lucasaw2.hammersenchantments.platform;

/**
 * Added to every living entity by a mixin: remembers the damage left after armour and enchantments
 * (before absorption hearts) during the current hit, for {@link io.github.lucasaw2.hammersenchantments.platform.event.LivingDamageEvent.Post}.
 */
public interface DamageTracker {
    float hammersenchantments$getInflicted();

    void hammersenchantments$setInflicted(float damage);
}
