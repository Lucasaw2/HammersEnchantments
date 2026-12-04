package io.github.lucasaw2.hammersenchantments.hammer;

import com.mojang.serialization.MapCodec;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe condition {"type": "hammersenchantments:hammers_enabled"}: false when the hammers were turned off in
 * config/hammersenchantments-startup.toml, which removes the hammer and core recipes (and their recipe advancements).
 */
public record HammersEnabledCondition() implements ICondition {
    public static final HammersEnabledCondition INSTANCE = new HammersEnabledCondition();
    public static final MapCodec<HammersEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(IContext context) {
        return ModConfigs.hammersEnabled();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
