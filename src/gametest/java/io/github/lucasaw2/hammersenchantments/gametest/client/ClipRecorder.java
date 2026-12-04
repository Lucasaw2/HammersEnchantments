package io.github.lucasaw2.hammersenchantments.gametest.client;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Records short gameplay clips for the CurseForge page (only when -Dhammersenchantments.clips=true, see the
 * "recordClips" run). It creates a flat world, builds a small scene for each feature, plays it by itself and saves one
 * frame per tick (20 per second) in runs/clips/clips/&lt;clip&gt;/. The frames are turned into GIFs with ffmpeg
 * (see tools/make_gifs.sh).
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
public final class ClipRecorder {
    private static final boolean ENABLED = Boolean.getBoolean("hammersenchantments.clips");

    private record Step(String name, int waitAfter, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final ExecutorService WRITER = Executors.newFixedThreadPool(4, runnable -> {
        Thread thread = new Thread(runnable, "clip-writer");
        thread.setDaemon(true);
        return thread;
    });
    private static boolean worldRequested;
    private static int ticksInWorld;
    private static int wait;
    private static String clip;
    private static int frame;
    private static BlockPos miningTarget;

    private static boolean muted;

    private ClipRecorder() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!muted) {
            muted = true;
            ClientAutoTest.mute(mc); // the clips are silent GIFs anyway
        }
        if (!worldRequested && mc.screen instanceof TitleScreen) {
            worldRequested = true;
            createWorld(mc);
            return;
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (ticksInWorld++ == 0) {
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
            mc.options.fov().set(80);
            plan();
        }
        if (mc.screen instanceof PauseScreen) {
            mc.setScreen(null);
        }
        if (miningTarget != null && mc.gameMode != null) {
            if (mc.level.getBlockState(miningTarget).isAir()) {
                miningTarget = null;
            } else {
                mc.gameMode.continueDestroyBlock(miningTarget, Direction.NORTH);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }
        mc.getToasts().clear(); // no pop-ups (recipes, advancements, tutorial) in the pictures
        if (clip != null) {
            capture(mc);
        }
        if (ticksInWorld < 100) {
            return; // let the world and chunks load
        }
        if (wait > 0) {
            wait--;
            return;
        }
        Step step = STEPS.poll();
        if (step == null) {
            return;
        }
        try {
            step.action().run();
        } catch (Throwable t) {
            HammersEnchantments.LOGGER.error("[Clips] step {} failed", step.name(), t);
        }
        wait = step.waitAfter();
    }

    private static void step(String name, int waitAfter, Runnable action) {
        STEPS.add(new Step(name, waitAfter, action));
    }

    private static void command(String command) {
        Minecraft.getInstance().player.connection.sendCommand(command);
    }

    private static void createWorld(Minecraft mc) {
        String id = "clips_" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(id, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(12345L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                mc.screen);
    }

    // ------------------------------------------------------------------ recording

    private static void start(String name) {
        step("start " + name, 0, () -> {
            Minecraft.getInstance().gui.getChat().clearMessages(false);
            clip = name;
            frame = 0;
        });
    }

    private static void stop() {
        step("stop", 5, () -> {
            HammersEnchantments.LOGGER.info("[Clips] {}: {} frames", clip, frame);
            clip = null;
        });
    }

    private static void capture(Minecraft mc) {
        Path file = mc.gameDirectory.toPath().resolve("clips").resolve(clip).resolve(String.format("f%04d.png", frame++));
        NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget()); // read on the render thread, written in the background
        WRITER.execute(() -> {
            try (image) {
                Files.createDirectories(file.getParent());
                image.writeToFile(file);
            } catch (Exception e) {
                HammersEnchantments.LOGGER.warn("[Clips] cannot write {}", file, e);
            }
        });
    }

    private static void mine(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.startDestroyBlock(pos, Direction.NORTH);
        mc.player.swing(InteractionHand.MAIN_HAND);
        miningTarget = pos;
    }

    private static int logs(BlockPos base) {
        int count = 0;
        for (int y = 0; y < 10; y++) {
            if (Minecraft.getInstance().level.getBlockState(base.above(y)).is(BlockTags.LOGS)) {
                count++;
            }
        }
        return count;
    }

    private static void keys(boolean forward, boolean sneak) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.keyUp.setDown(forward);
        mc.options.keyShift.setDown(sneak);
    }

    // ------------------------------------------------------------------ the clips

    private static void plan() {
        step("setup", 20, () -> {
            command("gamerule sendCommandFeedback false");
            command("gamerule doDaylightCycle false");
            command("gamerule doWeatherCycle false");
            command("time set 5000");
            command("weather clear");
            command("recipe give @s *");          // no "new recipe" pop-ups while recording
            command("advancement grant @s everything");
            command("gamemode survival");
        });

        // 1. Destructor hammer: one 5x5x5 bite in a stone hill with ores, then walk in and collect
        step("hammer scene", 60, () -> {
            command("fill -6 -60 3 6 -56 11 minecraft:stone");
            Random random = new Random(7);
            for (int x = -3; x <= 3; x++) {
                for (int y = -60; y <= -56; y++) {
                    for (int z = 3; z <= 8; z++) {
                        double r = random.nextDouble();
                        String block = r < 0.10 ? "andesite" : r < 0.15 ? "granite" : r < 0.20 ? "coal_ore"
                                : r < 0.23 ? "iron_ore" : r < 0.25 ? "copper_ore" : r < 0.27 ? "diorite" : null;
                        if (block != null) {
                            command("setblock " + x + " " + y + " " + z + " minecraft:" + block);
                        }
                    }
                }
            }
            command("clear @s");
            command("item replace entity @s weapon.mainhand with hammersenchantments:diamond_destructor_hammer");
            command("tp @s 0.5 -60 -0.5 0 -14");
            command("kill @e[type=item]");
            command("xp set @s 0 levels");
            command("xp set @s 0 points");
        });
        start("hammer");
        step("hammer look", 24, () -> {
        });
        step("hammer mine", 34, () -> mine(new BlockPos(0, -58, 3)));
        step("hammer walk", 26, () -> keys(true, false));
        step("hammer stand", 34, () -> keys(false, false));
        stop();

        // 2. Vein Miner: sneak, mine one iron ore, the whole vein comes out
        step("vein scene", 60, () -> {
            command("fill 95 -60 4 106 -54 7 minecraft:stone");
            int[][] vein = {{-2, -59, 4}, {-1, -59, 4}, {-1, -58, 4}, {0, -58, 4}, {1, -58, 4}, {1, -57, 4}, {2, -57, 4},
                    {3, -57, 4}, {3, -58, 4}, {4, -59, 4}, {0, -59, 5}, {2, -58, 5}, {1, -57, 5}};
            for (int[] p : vein) {
                command("setblock " + (100 + p[0]) + " " + p[1] + " " + p[2] + " minecraft:iron_ore");
            }
            command("setblock 96 -57 4 minecraft:iron_ore");   // another vein: must stay
            command("setblock 105 -56 4 minecraft:coal_ore");
            command("setblock 97 -59 4 minecraft:andesite");
            command("clear @s");
            command("item replace entity @s weapon.mainhand with minecraft:diamond_pickaxe[enchantments={levels:{\"hammersenchantments:vein_miner\":3}}]");
            command("tp @s 100.5 -60 0.5 0 -19");
            command("kill @e[type=item]");
            keys(false, true);
        });
        start("vein_miner");
        step("vein look", 24, () -> {
        });
        step("vein mine", 50, () -> mine(new BlockPos(100, -58, 4)));
        step("vein stand", 10, () -> keys(false, false));
        stop();

        // 3. Lumberjack: sneak, cut one log, the whole (natural) tree falls, leaves decay
        // The player stands back so the whole tree is in the picture: a longer reach lets them chop the bottom log
        BlockPos trunk = new BlockPos(200, -60, 7);
        step("tree scene", 80, () -> {
            command("gamerule randomTickSpeed 3");
            command("place feature minecraft:oak 200 -60 7");
            command("place feature minecraft:birch 191 -60 17");
            command("place feature minecraft:oak 209 -60 19");
            command("clear @s");
            command("item replace entity @s weapon.mainhand with minecraft:diamond_axe[enchantments={levels:{\"hammersenchantments:lumberjack\":3}}]");
            command("attribute @s minecraft:player.block_interaction_range base set 8");
            command("tp @s 200.5 -60 0.5 0 -10");
            command("kill @e[type=item]");
            keys(false, true);
        });
        start("lumberjack");
        step("tree look", 24, () -> {
            command("gamerule randomTickSpeed 300"); // leaves of the felled tree decay quickly
            HammersEnchantments.LOGGER.info("[Clips] trunk before: {} logs", logs(trunk));
        });
        step("tree mine", 70, () -> mine(trunk));
        step("tree stand", 10, () -> {
            keys(false, false);
            HammersEnchantments.LOGGER.info("[Clips] trunk after: {} logs", logs(trunk));
        });
        stop();

        step("finish", 20, () -> {
            command("gamerule randomTickSpeed 3");
            WRITER.shutdown();
            try {
                WRITER.awaitTermination(2, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        step("quit", 0, () -> Minecraft.getInstance().stop());
    }
}
