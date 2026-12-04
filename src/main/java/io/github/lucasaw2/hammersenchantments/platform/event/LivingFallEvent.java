package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.entity.LivingEntity;

/** An entity lands and may take fall damage: the damage multiplier can be changed. */
public final class LivingFallEvent {
    private final LivingEntity entity;
    private final double distance;
    private float damageMultiplier;

    public LivingFallEvent(LivingEntity entity, double distance, float damageMultiplier) {
        this.entity = entity;
        this.distance = distance;
        this.damageMultiplier = damageMultiplier;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public double getDistance() {
        return distance;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public void setDamageMultiplier(float damageMultiplier) {
        this.damageMultiplier = damageMultiplier;
    }
}
