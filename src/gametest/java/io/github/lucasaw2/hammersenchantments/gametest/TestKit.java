package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.lang.reflect.Field;
import java.util.UUID;

/** Small helpers shared by all GameTests. Coordinates are relative to the 11x11x11 test arena. */
public final class TestKit {
    /** Centre of the target wall. The player stands 4 blocks north of it, looking south. */
    public static final BlockPos CENTER = new BlockPos(5, 4, 6);

    private static final Field ORB_COUNT = field(ExperienceOrb.class, "count");
    private static final Field ATTACK_STRENGTH = field(LivingEntity.class, "attackStrengthTicker");
    static final Field STUCK_SPEED = field(Entity.class, "stuckSpeedMultiplier");
    private static final Field INVULNERABLE_TIME = field(Entity.class, "invulnerableTime");

    /** Removes the short invulnerability after a hit, so the next hit always counts. */
    public static void resetInvulnerability(Entity entity) {
        try {
            // In 26.2 living entities use this same field as their damage cooldown
            INVULNERABLE_TIME.setInt(entity, 0);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    private TestKit() {
    }

    /** Fills a cube of side `size` and `depth` blocks deep (towards +z) around CENTER. */
    public static void wall(GameTestHelper helper, BlockState state, int size, int depth) {
        int half = size / 2;
        for (int x = -half; x <= half; x++) {
            for (int y = -half; y <= half; y++) {
                for (int z = 0; z < depth; z++) {
                    helper.setBlock(CENTER.offset(x, y, z), state);
                }
            }
        }
    }

    public static int countBlocks(GameTestHelper helper, Block block, int size, int depth) {
        int half = size / 2;
        int found = 0;
        for (int x = -half; x <= half; x++) {
            for (int y = -half; y <= half; y++) {
                for (int z = 0; z < depth; z++) {
                    if (helper.getBlockState(CENTER.offset(x, y, z)).is(block)) {
                        found++;
                    }
                }
            }
        }
        return found;
    }

    /**
     * A survival player holding `tool`, standing north of CENTER and looking straight at it.
     * (26.1.2 has no survival mock server player, so a NeoForge fake player is used instead.)
     */
    public static ServerPlayer playerLookingAtCenter(GameTestHelper helper, ItemStack tool) {
        return lookAtCenter(helper, fakePlayer(helper, 0, 0, 0), tool);
    }

    /** Puts `player` 4 blocks north of CENTER, looking straight at it, holding `tool`. */
    public static ServerPlayer lookAtCenter(GameTestHelper helper, ServerPlayer player, ItemStack tool) {
        Vec3 target = Vec3.atCenterOf(helper.absolutePos(CENTER));
        double feetY = target.y - player.getEyeHeight();
        player.setPos(target.x, feetY, target.z - 4.0D);
        player.setYRot(0F);   // 0 = looking south (+z)
        player.setXRot(0F);
        player.setYHeadRot(0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        return player;
    }

    /** Mines CENTER exactly like a real player would (same server code path as a left click). */
    public static boolean mineCenter(GameTestHelper helper, ServerPlayer player) {
        return player.gameMode.destroyBlock(helper.absolutePos(CENTER));
    }

    public static int totalXp(GameTestHelper helper) {
        int total = 0;
        for (ExperienceOrb orb : helper.getEntities(EntityType.EXPERIENCE_ORB)) {
            try {
                total += orb.getValue() * ORB_COUNT.getInt(orb);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    public static int countDrops(GameTestHelper helper, Item item) {
        int total = 0;
        for (ItemEntity entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().is(item)) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    public static void enchant(GameTestHelper helper, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        stack.enchant(holder, level);
    }

    public static ResourceKey<Enchantment> modEnchantment(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, HammersEnchantments.id(name));
    }

    /**
     * A real survival player, connected like a client. NeoForge never gives advancements to fake players, so the
     * advancement tests use this one. Always remove it afterwards with {@link #leave}.
     */
    public static ServerPlayer survivalPlayer(GameTestHelper helper) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player"), false);
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(),
                cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        player.setHealth(player.getMaxHealth());
        return player;
    }

    public static void leave(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /** A NeoForge fake player (it has a dummy network connection, so effects and packets work). */
    public static ServerPlayer fakePlayer(GameTestHelper helper, double x, double y, double z) {
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-fake"));
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        player.setPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
        player.setHealth(player.getMaxHealth());
        return player;
    }

    public static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> key, int level) {
        ItemStack stack = new ItemStack(item);
        enchant(helper, stack, key, level);
        return stack;
    }

    /** A fully charged melee hit; returns the health the target lost. */
    public static float melee(Player player, LivingEntity target, ItemStack weapon) {
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        // Fake players do not tick, so apply the weapon attack damage by hand (1 = bare hand)
        double[] damage = {1.0D};
        weapon.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                damage[0] += modifier.amount();
            }
        });
        player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damage[0]);
        try {
            ATTACK_STRENGTH.setInt(player, 1000);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        resetInvulnerability(target);
        float before = target.getHealth();
        player.attack(target);
        return before - target.getHealth();
    }

    public static IronGolem golem(GameTestHelper helper, int x, int z) {
        return helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(x, 1, z));
    }

    public static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw helper.assertionException(Component.literal(message));
        }
    }
}
