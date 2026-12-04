package io.github.lucasaw2.hammersenchantments.hammer;

import com.mojang.serialization.MapCodec;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps;
import org.jspecify.annotations.Nullable;

/**
 * Recipe condition {"condition": "hammersenchantments:hammers_enabled"} (in "fabric:load_conditions"): false when the
 * hammers were turned off in config/hammersenchantments-startup.toml, which removes the hammer and core recipes
 * (and their recipe advancements).
 */
public record HammersEnabledCondition() implements ResourceCondition {
    public static final HammersEnabledCondition INSTANCE = new HammersEnabledCondition();
    public static final MapCodec<HammersEnabledCondition> CODEC = MapCodec.unit(INSTANCE);
    public static final ResourceConditionType<HammersEnabledCondition> TYPE = ResourceConditionType.create(HammersEnchantments.id("hammers_enabled"), CODEC);

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(RegistryOps.@Nullable RegistryInfoLookup registryInfo) {
        return ModConfigs.hammersEnabled();
    }
}
