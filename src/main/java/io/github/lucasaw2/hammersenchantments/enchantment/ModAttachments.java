package io.github.lucasaw2.hammersenchantments.enchantment;

import com.mojang.serialization.Codec;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

import java.util.UUID;
import java.util.function.Supplier;

/** Small pieces of state stored on entities (cooldowns, hit streaks...). */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, HammersEnchantments.MOD_ID);

    /** Transient combat / mining / movement memory of a living entity (not saved). */
    public static final Supplier<AttachmentType<State>> STATE = ATTACHMENT_TYPES.register("state",
            () -> AttachmentType.builder(State::new).build());

    /** Game time at which Last Stand can trigger again (saved, so relogging does not reset it). */
    public static final Supplier<AttachmentType<Long>> LAST_STAND_READY_AT = ATTACHMENT_TYPES.register("last_stand_ready_at",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("ready_at")).build());

    /** Auto Smelt turned off by the player with its key (saved, kept after death). */
    public static final Supplier<AttachmentType<Boolean>> AUTO_SMELT_DISABLED = ATTACHMENT_TYPES.register("auto_smelt_disabled",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("disabled")).copyOnDeath().build());

    /** Where an arrow was shot from (Longshot) and whether it is a ricochet copy. */
    public static final Supplier<AttachmentType<ArrowInfo>> ARROW = ATTACHMENT_TYPES.register("arrow",
            () -> AttachmentType.builder(ArrowInfo::new).build());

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
