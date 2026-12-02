import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Builds the mod logo / CurseForge icon (square) and a wide banner from the item icons as they look in game.
 * The Ascension Tome is drawn exactly like the in-game item: the vanilla enchanted book (read from the Minecraft jar
 * given as 3rd argument, never copied into the repository), with the same purple tint as
 * assets/hammersenchantments/items/ascension_tome.json and the mod's golden overlay on top.
 * Run from the repository root (after a first Gradle build, which creates the Minecraft jar):
 *   java tools/DrawLogo.java src/main/resources/logo.png docs/banner.png build/moddev/artifacts/minecraft-patched-26.3.0.119-merged.jar
 */
public class DrawLogo {
    private static final String TEXTURES = "src/main/resources/assets/hammersenchantments/textures/item/";

    public static void main(String[] args) throws Exception {
        BufferedImage hammer = ImageIO.read(new File(TEXTURES + "diamond_destructor_hammer.png"));
        BufferedImage tome = inGameTome(args[2]);

        // ---- Square icon 512x512
        BufferedImage icon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        background(g, 512, 512);
        sparkles(g, 512, 512, 18);
        drawPixels(g, hammer, 56, 40, 22);   // 352 px hammer
        drawPixels(g, tome, 296, 280, 12);   // 192 px tome, bottom right
        g.dispose();
        ImageIO.write(icon, "png", new File(args[0]));

        // ---- Banner 1200x300 for README / CurseForge description
        if (args.length > 1) {
            BufferedImage banner = new BufferedImage(1200, 300, BufferedImage.TYPE_INT_ARGB);
            Graphics2D b = banner.createGraphics();
            background(b, 1200, 300);
            sparkles(b, 1200, 300, 40);
            drawPixels(b, hammer, 12, 54, 12);
            drawPixels(b, tome, 1056, 86, 8);
            b.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            b.setFont(new Font("Segoe UI Black", Font.BOLD, 56));
            String title = "Hammers & Enchantments";
            int width = b.getFontMetrics().stringWidth(title);
            int x = (1200 - width) / 2;
            b.setColor(new Color(0x1C0F3A));
            b.drawString(title, x + 4, 158);
            b.setColor(new Color(0xFFD75E));
            b.drawString(title, x, 154);
            b.setFont(new Font("Segoe UI", Font.BOLD, 26));
            String subtitle = "3x3 to 5x5x5 hammers  -  44 vanilla+ enchantments  -  NeoForge";
            int sw = b.getFontMetrics().stringWidth(subtitle);
            b.setColor(new Color(0xEFE4C8));
            b.drawString(subtitle, (1200 - sw) / 2, 200);
            b.dispose();
            new File(args[1]).getParentFile().mkdirs();
            ImageIO.write(banner, "png", new File(args[1]));
        }
    }

    /** Same layers and tint as the in-game item model. */
    private static BufferedImage inGameTome(String minecraftJar) throws Exception {
        BufferedImage book;
        try (java.util.zip.ZipFile jar = new java.util.zip.ZipFile(minecraftJar)) {
            book = ImageIO.read(jar.getInputStream(jar.getEntry("assets/minecraft/textures/item/enchanted_book.png")));
        }
        BufferedImage overlay = ImageIO.read(new File(TEXTURES + "ascension_tome_overlay.png"));
        int tint = 0xB89CFF; // value -4678401 in ascension_tome.json
        BufferedImage tome = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int b = book.getRGB(x, y);
                int out = 0;
                if ((b >>> 24) != 0) {
                    int r = ((b >> 16) & 255) * ((tint >> 16) & 255) / 255;
                    int gr = ((b >> 8) & 255) * ((tint >> 8) & 255) / 255;
                    int bl = (b & 255) * (tint & 255) / 255;
                    // In game the enchantment glint adds a purple shimmer on top: add it so the logo looks the same
                    r = Math.min(255, r + 0x9A * 45 / 100);
                    gr = Math.min(255, gr + 0x55 * 45 / 100);
                    bl = Math.min(255, bl + 0xE0 * 45 / 100);
                    out = (b & 0xFF000000) | (r << 16) | (gr << 8) | bl;
                }
                int o = overlay.getRGB(x, y);
                tome.setRGB(x, y, (o >>> 24) != 0 ? o : out);
            }
        }
        return tome;
    }

    private static void background(Graphics2D g, int w, int h) {
        g.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) * 0.75f,
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(0x4B2A8A), new Color(0x2A1650), new Color(0x120827)}));
        g.fillRect(0, 0, w, h);
    }

    private static void sparkles(Graphics2D g, int w, int h, int count) {
        java.util.Random random = new java.util.Random(42);
        for (int i = 0; i < count; i++) {
            int x = random.nextInt(w);
            int y = random.nextInt(h);
            int s = 4 + random.nextInt(3) * 4;
            g.setColor(new Color(255, 230, 140, 90 + random.nextInt(120)));
            g.fillRect(x, y + s, s, s);
            g.fillRect(x + s, y, s, s);
            g.fillRect(x + s, y + 2 * s, s, s);
            g.fillRect(x + 2 * s, y + s, s, s);
        }
    }

    /** Nearest-neighbour upscale so the pixel art stays crisp. */
    private static void drawPixels(Graphics2D g, BufferedImage sprite, int x0, int y0, int scale) {
        for (int y = 0; y < sprite.getHeight(); y++) {
            for (int x = 0; x < sprite.getWidth(); x++) {
                int argb = sprite.getRGB(x, y);
                if ((argb >>> 24) == 0) {
                    continue;
                }
                g.setColor(new Color(argb, true));
                g.fillRect(x0 + x * scale, y0 + y * scale, scale, scale);
            }
        }
    }
}
