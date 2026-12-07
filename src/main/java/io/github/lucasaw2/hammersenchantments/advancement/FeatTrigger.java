package io.github.lucasaw2.hammersenchantments.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;

/**
 * Advancement trigger {@code hammersenchantments:feat}: something the mod made happen, with an amount.
 * <pre>
 * "trigger": "hammersenchantments:feat",
 * "conditions": { "feat": "hammer_area", "amount": { "min": 125 } }
 * </pre>
 */
public class FeatTrigger extends SimpleCriterionTrigger<FeatTrigger.TriggerInstance> {

    public enum Feat implements StringRepresentable {
        /** Blocks broken by one hammer swing (aimed block included). */
        HAMMER_AREA("hammer_area"),
        /** Blocks broken at once by Vein Miner (aimed block included). */
        VEIN_MINER("vein_miner"),
        /** Logs felled at once by Lumberjack (aimed log included). */
        LUMBERJACK("lumberjack"),
        /** Last Stand just protected the player. */
        LAST_STAND("last_stand"),
        /** Vampirism just healed the player (amount = level). */
        VAMPIRISM("vampirism"),
        /** An Ascension Tome was used in an anvil (amount = tomes now on the item). */
        ASCENSION_TOME("ascension_tome");

        public static final Codec<Feat> CODEC = StringRepresentable.fromEnum(Feat::values);
        private final String name;

        Feat(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Feat feat, int amount) {
        this.trigger(player, instance -> instance.matches(feat, amount));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Feat feat, MinMaxBounds.Ints amount)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Feat.CODEC.fieldOf("feat").forGetter(TriggerInstance::feat),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("amount", MinMaxBounds.Ints.ANY).forGetter(TriggerInstance::amount)
        ).apply(i, TriggerInstance::new));

        boolean matches(Feat feat, int amount) {
            return this.feat == feat && this.amount.matches(amount);
        }
    }
}
