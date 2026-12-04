package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** A living entity blocked (part of) a hit with its shield. */
public final class LivingShieldBlockEvent {
    private final LivingEntity entity;
    private final DamageSource source;
    private final float blockedDamage;
    private final boolean blocked;

    public LivingShieldBlockEvent(LivingEntity entity, DamageSource source, float blockedDamage, boolean blocked) {
        this.entity = entity;
        this.source = source;
        this.blockedDamage = blockedDamage;
        this.blocked = blocked;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public DamageSource getDamageSource() {
        return source;
    }

    public float getBlockedDamage() {
        return blockedDamage;
    }

    public boolean getBlocked() {
        return blocked;
    }
}
