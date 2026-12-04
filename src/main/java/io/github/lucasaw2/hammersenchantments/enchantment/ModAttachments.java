package io.github.lucasaw2.hammersenchantments.enchantment;

import com.mojang.serialization.Codec;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Small pieces of state stored on entities (cooldowns, hit streaks...), with Fabric's Data Attachment API.
 * Read them with {@code entity.getAttachedOrCreate(TYPE)}, change saved values with {@code entity.setAttached(TYPE, value)}.
 */
public final class ModAttachments {
    /** Transient combat / mining / movement memory of a living entity (not saved). */
    public static final AttachmentType<State> STATE = AttachmentRegistry.create(HammersEnchantments.id("state"),
            builder -> builder.initializer(State::new));

    /** Game time at which Last Stand can trigger again (saved, so relogging does not reset it). */
    public static final AttachmentType<Long> LAST_STAND_READY_AT = AttachmentRegistry.create(HammersEnchantments.id("last_stand_ready_at"),
            builder -> builder.initializer(() -> 0L).persistent(Codec.LONG));

    /** Auto Smelt turned off by the player with its key (saved, kept after death). */
    public static final AttachmentType<Boolean> AUTO_SMELT_DISABLED = AttachmentRegistry.create(HammersEnchantments.id("auto_smelt_disabled"),
            builder -> builder.initializer(() -> false).persistent(Codec.BOOL).copyOnDeath());

    /** Where an arrow was shot from (Longshot) and whether it is a ricochet copy. */
    public static final AttachmentType<ArrowInfo> ARROW = AttachmentRegistry.create(HammersEnchantments.id("arrow"),
            builder -> builder.initializer(ArrowInfo::new));

    /** Loads this class, which registers the attachment types. */
    public static void init() {
    }

    public static final class State {
        // Melee
        public boolean chargedAttack;
        public long chargedAttackTick = -1000;
        public @Nullable UUID lastTarget;
        public long lastHitTick = -1000;
        public int consecutiveHits;
        public long vampirismReadyAt;
        public long retaliationUntil;
        public int retaliationLevel;
        public long counterguardUntil;
        public int counterguardLevel;
        // Hunter's Mark (stored on the victim)
        public @Nullable UUID markedBy;
        public int markStacks;
        public long markTick = -1000;
        // Armour
        public long secondWindReadyAt;
        public long lastGlideTick = -1000;
        public int recoveryTicks;
        // Mining (Endurance)
        public @Nullable Object lastMinedBlock;
        public int miningStreak;
        public long lastMinedTick = -1000;
    }

    public static final class ArrowInfo {
        public @Nullable Vec3 shotFrom;
        public boolean ricochet;
    }

    private ModAttachments() {
    }
}
