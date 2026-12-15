package io.github.lucasaw2.hammersenchantments.gametest.client;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
import java.util.function.Supplier;

/**
 * Takes one picture of each hammer and core recipe in a crafting table, for the CurseForge page (only when
 * -Dhammersenchantments.recipes=true, see the "recordRecipes" run). The pictures are cropped to the crafting part of
 * the window and saved in runs/recipes/recipes/&lt;name&gt;.png, then the game quits.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
public final class RecipeShots {
    private static final boolean ENABLED = Boolean.getBoolean("hammersenchantments.recipes");
    /** Crafting screen size, and the height kept in the picture: title, grid, arrow and result, not the inventory. */
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int CROP_HEIGHT = 72;
    /** Bottom rows of the crafting screen (empty background and border) added under the grid to close the picture. */
    private static final int BOTTOM_BORDER = 5;

    private record Step(String name, int waitAfter, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static boolean worldRequested;
    private static int ticksInWorld;
    private static int wait;
    private static boolean muted;
    private static int saved;

    private RecipeShots() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!muted) {
            muted = true;
            ClientAutoTest.mute(mc);
        }
        if (!worldRequested && mc.gui.screen() instanceof TitleScreen) {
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
            plan();
        }
        if (mc.gui.screen() instanceof PauseScreen) {
            mc.gui.setScreen(null);
        }
        mc.gui.toastManager().clear(); // no pop-ups in the pictures
        if (ticksInWorld < 60) {
            return; // let the world load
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
            HammersEnchantments.LOGGER.error("[Recipes] step {} failed", step.name(), t);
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
        String id = "recipes_" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(id, GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(12345L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                mc.gui.screen());
    }

    /** Runs on the integrated server thread, with the server-side player. */
    private static void onServer(java.util.function.Consumer<ServerPlayer> action) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        java.util.UUID id = mc.player.getUUID();
        server.execute(() -> action.accept(server.getPlayerList().getPlayer(id)));
    }

    // ------------------------------------------------------------------ the pictures

    private static void plan() {
        step("setup", 20, () -> {
            command("gamerule send_command_feedback false");
            command("recipe give @s *"); // no "new recipe" pop-ups
            command("clear @s");
        });
        step("open crafting table", 20, () -> onServer(player -> {
            BlockPos pos = player.blockPosition().east(2);
            BlockState table = Blocks.CRAFTING_TABLE.defaultBlockState();
            player.level().setBlockAndUpdate(pos, table);
            player.openMenu(table.getMenuProvider(player.level(), pos));
        }));
        step("mouse away", 2, () -> ClientAutoTest.moveMouse(0, 0));

        Supplier<ItemLike> stick = () -> Items.STICK;
        hammer("stone_hammer", () -> Items.STONE, stick, null);
        hammer("iron_hammer", () -> Items.IRON_INGOT, stick, null);
        hammer("iron_impact_hammer", () -> Items.IRON_BLOCK, stick, HammerItems.IMPACT_CORE::get);
        hammer("iron_reinforced_hammer", () -> Items.IRON_BLOCK, stick, HammerItems.REINFORCED_CORE::get);
        hammer("iron_reinforced_impact_hammer", () -> Items.IRON_BLOCK, stick, HammerItems.REINFORCED_IMPACT_CORE::get);
        hammer("iron_destructor_hammer", () -> Items.IRON_BLOCK, stick, HammerItems.DESTRUCTOR_CORE::get);

        core("impact_core", () -> Items.REDSTONE, HammerItems.NETHERITE_HAMMER::get, () -> Items.IRON_BLOCK, () -> Items.GOLD_BLOCK);
        core("reinforced_core", () -> Items.REDSTONE_BLOCK, HammerItems.IMPACT_CORE::get, () -> Items.GOLD_BLOCK, () -> Items.GOLD_BLOCK);
        core("reinforced_impact_core", () -> Items.REDSTONE_BLOCK, HammerItems.REINFORCED_CORE::get, () -> Items.DIAMOND_BLOCK, () -> Items.GOLD_BLOCK);
        core("destruction_core", () -> Items.REDSTONE_BLOCK, HammerItems.REINFORCED_IMPACT_CORE::get, () -> Items.DIAMOND_BLOCK, () -> Items.DIAMOND_BLOCK);

        step("quit", 40, () -> {
            HammersEnchantments.LOGGER.info("[Recipes] done: {} pictures", saved);
            Minecraft.getInstance().stop();
        });
    }

    /** Hammer shape: "aba", " ba", " b " (a = material, b = stick), the core replaces the top stick. */
    private static void hammer(String name, Supplier<ItemLike> material, Supplier<ItemLike> stick, Supplier<ItemLike> core) {
        Supplier<ItemLike> top = core != null ? core : stick;
        shot(name, material, top, material, null, stick, material, null, stick, null);
    }

    /** Core shape: "aaa", "cbd", "aaa" (b = the item in the center). */
    private static void core(String name, Supplier<ItemLike> around, Supplier<ItemLike> center, Supplier<ItemLike> left, Supplier<ItemLike> right) {
        shot(name, around, around, around, left, center, right, around, around, around);
    }

    @SafeVarargs
    private static void shot(String name, Supplier<ItemLike>... grid) {
        step("fill " + name, 10, () -> onServer(player -> {
            if (player.containerMenu instanceof CraftingMenu menu) {
                for (int i = 0; i < 9; i++) {
                    menu.getSlot(1 + i).set(grid[i] == null ? ItemStack.EMPTY : new ItemStack(grid[i].get()));
                }
            } else {
                HammersEnchantments.LOGGER.error("[Recipes] no crafting table open for {}", name);
            }
        }));
        step("picture " + name, 5, () -> capture(name));
    }

    private static void capture(String name) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.gui.screen() instanceof CraftingScreen)) {
            HammersEnchantments.LOGGER.error("[Recipes] {}: the crafting screen is not open", name);
            return;
        }
        int guiWidth = mc.getWindow().getGuiScaledWidth();
        int guiHeight = mc.getWindow().getGuiScaledHeight();
        Path file = mc.gameDirectory.toPath().resolve("recipes").resolve(name + ".png");
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> {
            double scale = (double) image.getWidth() / guiWidth;
            int x = (int) Math.round((guiWidth - GUI_WIDTH) / 2 * scale);
            int y = (int) Math.round((guiHeight - GUI_HEIGHT) / 2 * scale);
            int width = (int) Math.round(GUI_WIDTH * scale);
            int top = (int) Math.round(CROP_HEIGHT * scale);
            int bottom = (int) Math.round(BOTTOM_BORDER * scale);
            int bottomStart = (int) Math.round((GUI_HEIGHT - BOTTOM_BORDER) * scale);
            try (image; NativeImage out = new NativeImage(width, top + bottom, false)) {
                for (int j = 0; j < top + bottom; j++) {
                    int sourceY = y + (j < top ? j : bottomStart + j - top); // then the real bottom border of the window
                    for (int i = 0; i < width; i++) {
                        out.setPixel(i, j, image.getPixel(x + i, sourceY));
                    }
                }
                Files.createDirectories(file.getParent());
                out.writeToFile(file);
                saved++;
                HammersEnchantments.LOGGER.info("[Recipes] saved {}", file.getFileName());
            } catch (Exception e) {
                HammersEnchantments.LOGGER.error("[Recipes] cannot write {}", file, e);
            }
        });
    }
}
