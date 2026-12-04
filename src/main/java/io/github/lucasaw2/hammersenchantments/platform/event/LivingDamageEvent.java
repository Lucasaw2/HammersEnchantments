package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class LivingDamageEvent {
    private LivingDamageEvent() {
    }

    /** Damage was really dealt to the entity (after armour, protection and absorption), even if the hit kills it. */
    public static final class Post {
        private final LivingEntity entity;
        private final DamageSource source;
        private final float inflictedDamage;

        public Post(LivingEntity entity, DamageSource source, float inflictedDamage) {
            this.entity = entity;
            this.source = source;
            this.inflictedDamage = inflictedDamage;
        }

        public LivingEntity getEntity() {
            return entity;
        }

        public DamageSource getSource() {
            return source;
        }

        public float getInflictedDamage() {
            return inflictedDamage;
        }
    }
}
