package io.github.lucasaw2.hammersenchantments.gametest.client;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Automatic in-game test of the real client (only when -Dhammersenchantments.autotest=true, see the
 * "clientAutoTest" run). It creates a flat creative world, then:
 * <ol>
 *     <li>shows the hammer outline and mines a 5x5 area for real (screenshots),</li>
 *     <li>runs /enchant for every enchantment of the mod on a matching item and checks the game's answer,</li>
 *     <li>measures the screen brightness in a dark room with and without Nightwalker,</li>
 *     <li>records how smoothly Magnetism pulls an item,</li>
 *     <li>checks that Wall Grip slows a fall along a wall and prevents fall damage,</li>
 *     <li>takes screenshots of the creative tab and tooltips, in English then in French.</li>
 * </ol>
 * Results: runs/autotest/autotest/report.txt and runs/autotest/screenshots/*.png
 */
public final class ClientAutoTest {
    private static final boolean ENABLED = Boolean.getBoolean("hammersenchantments.autotest");

    private record Step(String name, int waitAfter, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final List<String> REPORT = new ArrayList<>();
    private static final List<String> CHAT_KEYS = new ArrayList<>();
    private static final List<String> CHAT_LOG = new ArrayList<>();
    private static final List<String> BOOKS = List.of("vein_miner", "auto_smelt", "magnetism", "lumberjack", "last_stand", "wall_grip", "crushing", "endurance", "vampirism");
    private static final java.util.Map<String, Integer> BOOK_LEVELS = java.util.Map.of("vein_miner", 3, "auto_smelt", 1, "magnetism", 3, "lumberjack", 3, "last_stand", 3, "wall_grip", 2, "crushing", 1, "endurance", 3, "vampirism", 3);
    private static boolean worldRequested;
    private static int ticksInWorld;
    private static int wait;
    private static int failures;

    // Measurements filled by asynchronous callbacks / per-tick probes
    private static double brightnessWithout = -1;
    private static double brightnessWith = -1;
    private static final List<Double> magnetDistances = new ArrayList<>();
    private static boolean recordMagnet;
    private static final List<Double> wallGripSpeeds = new ArrayList<>();
    private static boolean recordWallGrip;
    private static BlockPos miningTarget;

    private ClientAutoTest() {
    }

    // ------------------------------------------------------------------ plumbing

    private static boolean muted;

    /** Automated runs never make noise: master volume 0, saved so the next runs start silent too. */
    static void mute(Minecraft mc) {
        mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0);
        mc.options.save();
    }

    /** Called at the end of every client tick (registered by GameTestClient). */
    public static void onTick() {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!muted) {
            muted = true;
            mute(mc);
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
            // The window may not have the focus: never pause the game, no tutorial pop-ups
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
            plan();
        }
        if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) {
            mc.setScreen(null);
        }
        probe(mc);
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
            fail(step.name() + " crashed: " + t);
            HammersEnchantments.LOGGER.error("[AutoTest] step {} failed", step.name(), t);
        }
        wait = step.waitAfter();
    }

    /** Called for every chat and system message (registered by GameTestClient). */
    public static void onChat(net.minecraft.network.chat.Component message) {
        if (!ENABLED) {
            return;
        }
        CHAT_LOG.add(message.getString());
        if (message.getContents() instanceof TranslatableContents contents) {
            CHAT_KEYS.add(contents.getKey());
        }
    }

    /** EMI builds its item list in the background after joining the world: retry for up to ~30 seconds. */
    private static void checkEmi(int attemptsLeft) {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("emi")) {
            info("EMI not installed, skipped");
            return;
        }
        long tomes = io.github.lucasaw2.hammersenchantments.compat.emi.EmiCompat.tomesInIndex();
        int expected = io.github.lucasaw2.hammersenchantments.ascension.Ascension.ascendable(Minecraft.getInstance().level.registryAccess()).size();
        if (tomes != expected && attemptsLeft > 0) {
            STEPS.addFirst(new Step("check emi (waiting for EMI)", 20, () -> checkEmi(attemptsLeft - 1)));
            return;
        }
        check(tomes == expected && tomes > 1, "EMI shows " + tomes + " Ascension Tomes (one per enchantment: " + expected + ")");
    }

    private static void step(String name, int waitAfter, Runnable action) {
        STEPS.add(new Step(name, waitAfter, action));
    }

    private static void command(String command) {
        Minecraft.getInstance().player.connection.sendCommand(command);
    }

    private static void pass(String message) {
        REPORT.add("PASS  " + message);
        HammersEnchantments.LOGGER.info("[AutoTest] PASS {}", message);
    }

    private static void fail(String message) {
        failures++;
        REPORT.add("FAIL  " + message);
        HammersEnchantments.LOGGER.error("[AutoTest] FAIL {}", message);
    }

    private static void info(String message) {
        REPORT.add("INFO  " + message);
        HammersEnchantments.LOGGER.info("[AutoTest] {}", message);
    }

    private static void check(boolean ok, String message) {
        if (ok) {
            pass(message);
        } else {
            fail(message);
        }
    }

    /** Clears chat and pop-ups, then takes the screenshot a few ticks later (clean pictures for CurseForge). */
    private static void shot(String name) {
        step("clean before " + name, 4, () -> {
            Minecraft.getInstance().gui.getChat().clearMessages(false);
            Minecraft.getInstance().getToasts().clear();
        });
        step("screenshot " + name, 5, () -> screenshot(name));
    }

    private static void screenshot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), message -> info("screenshot " + name + ".png"));
    }

    /** Average brightness (0-255) of the middle of the screen. */
    private static void measureBrightness(java.util.function.DoubleConsumer result) {
        try (NativeImage img = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) {
            int w = img.getWidth();
            int h = img.getHeight();
            long sum = 0;
            int count = 0;
            for (int y = h / 4; y < h * 3 / 5; y += 2) {
                for (int x = w / 4; x < w * 3 / 4; x += 2) {
                    int c = img.getPixelRGBA(x, y); // ABGR: the three colour channels are summed, order does not matter
                    sum += ((c >> 16) & 0xFF) + ((c >> 8) & 0xFF) + (c & 0xFF);
                    count += 3;
                }
            }
            result.accept(count == 0 ? 0 : (double) sum / count);
        }
    }

    private static void createWorld(Minecraft mc) {
        String id = "autotest_" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(id, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(12345L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                mc.screen);
    }

    /** Things measured every tick while a step is running. */
    private static void probe(Minecraft mc) {
        if (recordMagnet) {
            double best = Double.MAX_VALUE;
            for (ItemEntity item : mc.level.getEntitiesOfClass(ItemEntity.class, mc.player.getBoundingBox().inflate(10))) {
                best = Math.min(best, item.distanceTo(mc.player));
            }
            magnetDistances.add(best == Double.MAX_VALUE ? 0.0D : best);
        }
        if (recordWallGrip && !mc.player.onGround()) {
            wallGripSpeeds.add(mc.player.getDeltaMovement().y);
        }
        if (miningTarget != null && mc.gameMode != null) {
            if (mc.level.getBlockState(miningTarget).isAir()) {
                miningTarget = null;
            } else {
                mc.gameMode.continueDestroyBlock(miningTarget, Direction.NORTH);
            }
        }
    }

    // ------------------------------------------------------------------ the test plan

    private static void plan() {
        info("Hammers & Enchantments client auto-test");
        step("setup", 20, () -> {
            command("time set noon");
            command("weather clear");
        });

        // 1. Hammer outline + real mining
        step("build wall", 20, () -> {
            command("fill -3 -60 4 3 -54 4 minecraft:stone");
            command("setblock 1 -57 4 minecraft:diamond_ore");
            command("setblock -1 -58 4 minecraft:iron_ore");
            command("setblock 1 -59 4 minecraft:obsidian");
            command("item replace entity @s weapon.mainhand with hammersenchantments:diamond_reinforced_hammer");
            command("tp @s 0.5 -60 0.5 0 -14");
        });
        shot("01_hammer_outline_5x5");
        step("survival", 20, () -> command("gamemode survival"));
        step("mine with hammer", 80, () -> {
            BlockPos target = new BlockPos(0, -58, 4);
            Minecraft.getInstance().gameMode.startDestroyBlock(target, Direction.NORTH);
            miningTarget = target;
        });
        step("check mined area", 5, () -> {
            var level = Minecraft.getInstance().level;
            int mined = 0;
            for (int x = -2; x <= 2; x++) {
                for (int y = -59; y <= -55; y++) {
                    if (level.getBlockState(new BlockPos(x, y, 4)).isAir()) {
                        mined++;
                    }
                }
            }
            check(mined == 24, "Hammer 5x5 mined " + mined + " blocks of 25 (the obsidian must stay: safety rule)");
            check(level.getBlockState(new BlockPos(1, -59, 4)).is(Blocks.OBSIDIAN), "Obsidian next to the stone was kept");
            check(level.getBlockState(new BlockPos(3, -58, 4)).is(Blocks.STONE), "Blocks outside the 5x5 were not touched");
        });
        shot("02_hammer_after_mining");

        // 2. /enchant every enchantment
        step("prepare enchant", 10, () -> {
            command("gamemode creative");
            CHAT_KEYS.clear();
        });
        var registry = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<String> tested = new ArrayList<>();
        for (Field field : ModEnchantments.class.getDeclaredFields()) {
            if (field.getType() != ResourceKey.class) {
                continue;
            }
            ResourceKey<Enchantment> key;
            try {
                @SuppressWarnings("unchecked") ResourceKey<Enchantment> k = (ResourceKey<Enchantment>) field.get(null);
                key = k;
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
            var holder = registry.getOrThrow(key);
            var item = holder.value().definition().supportedItems().stream().findFirst().orElseThrow();
            String itemId = BuiltInRegistries.ITEM.getKey(item.value()).toString();
            int level = holder.value().getMaxLevel();
            tested.add(key.location().getPath() + " " + level + " on " + itemId);
            step("enchant " + key.location().getPath(), 3, () -> {
                command("item replace entity @s weapon.mainhand with " + itemId);
                command("enchant @s " + key.location() + " " + level);
            });
        }
        step("check enchant answers", 5, () -> {
            long ok = CHAT_KEYS.stream().filter(k -> k.equals("commands.enchant.success.single")).count();
            List<String> errors = CHAT_KEYS.stream().filter(k -> k.startsWith("commands.enchant.failed")).toList();
            info("/enchant tested: " + String.join(", ", tested));
            check(ok == tested.size() && errors.isEmpty(), "/enchant accepted " + ok + " / " + tested.size() + " enchantments" + (errors.isEmpty() ? "" : ", errors: " + errors));
        });

        // JEI (installed in dev runs): one entry per Ascension Tome
        step("check jei", 5, () -> {
            if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jei")) {
                info("JEI not installed, skipped");
                return;
            }
            var runtime = io.github.lucasaw2.hammersenchantments.compat.jei.JeiCompat.runtime();
            if (runtime == null) {
                fail("JEI runtime not available");
                return;
            }
            long tomes = runtime.getIngredientManager().getAllItemStacks().stream()
                    .filter(stack -> stack.is(io.github.lucasaw2.hammersenchantments.ascension.Ascension.TOME.get())).count();
            int expected = io.github.lucasaw2.hammersenchantments.ascension.Ascension.ascendable(Minecraft.getInstance().level.registryAccess()).size();
            check(tomes == expected && tomes > 1, "JEI shows " + tomes + " Ascension Tomes (one per enchantment: " + expected + ")");
        });

        // EMI (installed in dev runs with -Precipe_viewer=emi): one entry per Ascension Tome
        step("check emi", 5, () -> checkEmi(30));

        // 3. Nightwalker brightness in a dark room
        step("dark room", 60, () -> {
            command("time set midnight");
            command("fill 20 -60 20 26 -54 26 minecraft:stone hollow");
            command("tp @s 23 -59 23 0 0");
            command("item replace entity @s weapon.mainhand with minecraft:air");
            command("item replace entity @s armor.head with minecraft:air");
        });
        step("measure without", 5, () -> {
            screenshot("03_dark_room_without_nightwalker");
            measureBrightness(v -> brightnessWithout = v);
        });
        step("equip nightwalker", 60, () -> command("item replace entity @s armor.head with minecraft:iron_helmet[enchantments={\"hammersenchantments:nightwalker\":1}]"));
        step("measure with", 20, () -> {
            screenshot("04_dark_room_with_nightwalker");
            measureBrightness(v -> brightnessWith = v);
        });
        step("check nightwalker", 5, () -> check(brightnessWith > brightnessWithout + 4,
                String.format("Nightwalker brightens dark places: %.1f -> %.1f (0-255)", brightnessWithout, brightnessWith)));

        // 4. Magnetism smoothness
        step("magnet setup", 20, () -> {
            command("time set noon");
            command("item replace entity @s armor.head with minecraft:air");
            command("gamemode survival");
            command("tp @s 60.5 -60 60.5 0 0");
            command("item replace entity @s weapon.mainhand with minecraft:iron_pickaxe[enchantments={\"hammersenchantments:magnetism\":3}]");
        });
        step("magnet run", 40, () -> {
            magnetDistances.clear();
            command("summon item 60.5 -60 66.5 {Item:{id:\"minecraft:diamond\",count:1}}");
            recordMagnet = true;
        });
        step("check magnet", 5, () -> {
            recordMagnet = false;
            List<Double> d = magnetDistances.stream().filter(v -> v > 0).toList();
            double biggestJump = 0;
            int stuck = 0;
            for (int i = 1; i < d.size(); i++) {
                double jump = d.get(i - 1) - d.get(i);
                biggestJump = Math.max(biggestJump, Math.abs(jump));
                if (Math.abs(jump) < 0.01) {
                    stuck++;
                }
            }
            info("Magnetism distances per tick: " + d.stream().map(v -> String.format("%.2f", v)).toList());
            boolean pickedUp = Minecraft.getInstance().player.getInventory().countItem(Items.DIAMOND) > 0;
            check(pickedUp, "Magnetism III brought a diamond from 6 blocks away into the inventory");
            check(biggestJump < 1.0 && stuck <= d.size() / 3, String.format("Magnetism movement is smooth (biggest jump %.2f blocks/tick, %d still ticks)", biggestJump, stuck));
        });

        // 5. Wall Grip: slide down a wall from 20 blocks without fall damage
        step("wall setup", 20, () -> {
            command("fill 41 -60 30 41 -30 50 minecraft:stone");
            command("item replace entity @s weapon.mainhand with minecraft:air");
            command("item replace entity @s armor.feet with minecraft:iron_boots[enchantments={\"hammersenchantments:wall_grip\":1}]");
            command("effect clear @s");
            command("tp @s 40.69 -40 40.5 -90 0");
        });
        step("wall fall", 220, () -> {
            wallGripSpeeds.clear();
            recordWallGrip = true;
            Minecraft.getInstance().options.keyUp.setDown(true);
        });
        step("check wall grip", 5, () -> {
            recordWallGrip = false;
            Minecraft.getInstance().options.keyUp.setDown(false);
            var player = Minecraft.getInstance().player;
            double fastest = wallGripSpeeds.stream().mapToDouble(v -> v).min().orElse(0);
            check(player.onGround() && wallGripSpeeds.size() > 40 && fastest > -0.2, String.format("Wall Grip I: fastest fall along the wall %.2f blocks/tick (normal falling reaches -2.5)", fastest));
            check(player.getHealth() >= player.getMaxHealth() - 0.01, "Wall Grip: no fall damage after sliding down 20 blocks (health " + player.getHealth() + ")");
        });

        // 5b. Auto Smelt toggle key (N): press it for real, mine iron ore, press again
        step("auto smelt setup", 20, () -> {
            command("gamemode survival");
            command("item replace entity @s armor.feet with minecraft:air");
            command("fill 79 -60 82 81 -58 82 minecraft:iron_ore");
            command("tp @s 80.5 -60 80.5 0 0");
            command("item replace entity @s weapon.mainhand with minecraft:iron_pickaxe[enchantments={\"hammersenchantments:auto_smelt\":1}]");
            command("kill @e[type=item]");
        });
        step("press toggle (off)", 15, () -> {
            CHAT_KEYS.clear();
            KeyMapping.click(net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(io.github.lucasaw2.hammersenchantments.client.ModKeys.TOGGLE_AUTO_SMELT));
        });
        step("mine with auto smelt off", 60, () -> {
            check(CHAT_KEYS.contains("hammersenchantments.message.auto_smelt_off"), "Toggle key turned Auto Smelt off (message shown)");
            BlockPos target = new BlockPos(80, -60, 82);
            Minecraft.getInstance().gameMode.startDestroyBlock(target, Direction.NORTH);
            miningTarget = target;
        });
        step("check raw iron", 5, () -> {
            check(itemsNear(new BlockPos(80, -60, 82), Items.RAW_IRON) > 0 && itemsNear(new BlockPos(80, -60, 82), Items.IRON_INGOT) == 0,
                    "Auto Smelt off: iron ore dropped raw iron");
            command("kill @e[type=item]");
            command("clear @s minecraft:raw_iron");
            CHAT_KEYS.clear();
            KeyMapping.click(net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(io.github.lucasaw2.hammersenchantments.client.ModKeys.TOGGLE_AUTO_SMELT));
        });
        step("mine with auto smelt on", 60, () -> {
            check(CHAT_KEYS.contains("hammersenchantments.message.auto_smelt_on"), "Toggle key turned Auto Smelt back on (message shown)");
            BlockPos target = new BlockPos(80, -59, 82);
            Minecraft.getInstance().gameMode.startDestroyBlock(target, Direction.NORTH);
            miningTarget = target;
        });
        step("check ingot", 5, () -> check(itemsNear(new BlockPos(80, -59, 82), Items.IRON_INGOT) > 0,
                "Auto Smelt on again: iron ore dropped an iron ingot"));

        // 6. Creative tab and tooltips, English then French
        step("creative tab en", 20, () -> {
            command("gamemode creative");
            command("item replace entity @s armor.feet with minecraft:air");
            command("clear @s");
            for (String book : BOOKS) {
                command("give @s minecraft:enchanted_book[stored_enchantments={\"hammersenchantments:" + book + "\":" + BOOK_LEVELS.get(book) + "}]");
            }
            openScreen();
        });
        step("select tab en", 10, () -> selectTab(HammersEnchantments.TAB.get(), 29));
        shot("05_creative_tab_tome_tooltip_en");
        step("hover hammer", 10, () -> hoverSlot(17));
        shot("06_creative_tab_hammer_tooltip_en");
        // English description of a few enchanted books (hotbar of the creative "Survival Inventory" tab)
        step("inventory en", 10, () -> selectTab(BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.INVENTORY), -1));
        for (int i = 0; i < BOOKS.size(); i++) {
            int slot = i;
            step("hover book " + BOOKS.get(i), 3, () -> hoverHotbar(slot));
            shot(String.format("10_book_en_%02d_%s", i + 1, BOOKS.get(i)));
        }
        step("switch to french", 400, () -> {
            Minecraft mc = Minecraft.getInstance();
            mc.setScreen(null);
            mc.options.languageCode = "fr_fr";
            mc.getLanguageManager().setSelected("fr_fr");
            mc.reloadResourcePacks();
        });
        step("creative tab fr", 40, ClientAutoTest::openScreen);
        step("select tab fr", 10, () -> selectTab(HammersEnchantments.TAB.get(), 29));
        shot("07_onglet_creatif_tome_fr");
        step("inventory fr", 10, () -> selectTab(BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.INVENTORY), -1));
        shot("08_livre_description_fr");

        // 7. Advancement tab (key L): a few unlocked, the rest still to do
        step("advancements grant", 20, () -> {
            Minecraft.getInstance().setScreen(null);
            for (String name : List.of("first_hammer", "hammer_core", "destructor_hammer", "new_enchantment", "ascension_tome", "timber")) {
                command("advancement grant @s only hammersenchantments:" + name);
            }
        });
        step("advancements open", 20, () -> {
            Minecraft mc = Minecraft.getInstance();
            var advancements = mc.player.connection.getAdvancements();
            mc.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(advancements));
            advancements.setSelectedTab(advancements.get(HammersEnchantments.id("root")), true);
        });
        step("check advancements", 5, () -> {
            var advancements = Minecraft.getInstance().player.connection.getAdvancements();
            long shown = advancements.getTree().nodes().stream()
                    .filter(node -> node.holder().id().getNamespace().equals(HammersEnchantments.MOD_ID) && node.holder().value().display().isPresent())
                    .count();
            check(shown == 15, "Advancement tab shows " + shown + " advancements (expected 15)");
        });
        shot("09_progres_fr");

        // Done
        step("finish", 40, () -> {
            Minecraft.getInstance().setScreen(null);
            info(failures == 0 ? "ALL CHECKS PASSED" : failures + " CHECK(S) FAILED");
            REPORT.add("");
            REPORT.add("---- chat messages received ----");
            REPORT.addAll(CHAT_LOG);
            try {
                Path out = Minecraft.getInstance().gameDirectory.toPath().resolve("autotest");
                Files.createDirectories(out);
                Files.write(out.resolve("report.txt"), REPORT);
            } catch (IOException e) {
                HammersEnchantments.LOGGER.error("[AutoTest] cannot write report", e);
            }
        });
        step("back to english", 5, () -> {
            // So that the next run starts in English again
            Minecraft mc = Minecraft.getInstance();
            mc.options.languageCode = "en_us";
            mc.options.save();
        });
        step("quit", 0, () -> Minecraft.getInstance().stop());
    }

    private static int itemsNear(BlockPos pos, net.minecraft.world.item.Item item) {
        int count = 0;
        for (ItemEntity entity : Minecraft.getInstance().level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(3))) {
            if (entity.getItem().is(item)) {
                count += entity.getItem().getCount();
            }
        }
        return count + Minecraft.getInstance().player.getInventory().countItem(item); // it may already be picked up
    }

    // ------------------------------------------------------------------ creative screen helpers

    private static void openScreen() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), true));
    }

    private static void selectTab(CreativeModeTab tab, int hoverSlot) {
        if (!(Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen screen)) {
            fail("creative screen is not open");
            return;
        }
        // Fabric API splits the tabs into pages: setSelectedItemGroup also opens the tab's page
        FabricCreativeInventoryScreen pages = (FabricCreativeInventoryScreen) screen;
        pages.setSelectedItemGroup(tab);
        if (pages.getSelectedItemGroup() != tab) {
            fail("could not select the creative tab " + tab.getDisplayName().getString());
        }
        if (hoverSlot >= 0) {
            hoverSlot(hoverSlot);
        } else {
            hoverHotbar(0);
        }
    }

    /** Puts the mouse over item slot `index` of a creative tab (9 per row). */
    private static void hoverSlot(int index) {
        Minecraft mc = Minecraft.getInstance();
        int left = (mc.getWindow().getGuiScaledWidth() - 195) / 2;
        int top = (mc.getWindow().getGuiScaledHeight() - 136) / 2;
        moveMouse(left + 9 + (index % 9) * 18 + 8, top + 18 + (index / 9) * 18 + 8);
    }

    /** Puts the mouse over a hotbar slot of the creative "Survival Inventory" tab. */
    private static void hoverHotbar(int slot) {
        Minecraft mc = Minecraft.getInstance();
        int left = (mc.getWindow().getGuiScaledWidth() - 195) / 2;
        int top = (mc.getWindow().getGuiScaledHeight() - 136) / 2;
        moveMouse(left + 9 + slot * 18 + 8, top + 112 + 8);
    }

    private static void moveMouse(int guiX, int guiY) {
        Minecraft mc = Minecraft.getInstance();
        double scale = (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth();
        try {
            Field x = MouseHandler.class.getDeclaredField("xpos");
            Field y = MouseHandler.class.getDeclaredField("ypos");
            x.setAccessible(true);
            y.setAccessible(true);
            x.setDouble(mc.mouseHandler, guiX * scale);
            y.setDouble(mc.mouseHandler, guiY * scale);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
