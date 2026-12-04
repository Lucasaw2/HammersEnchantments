import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Builds the mod logo / CurseForge icon (square) and a wide banner from the item icons as they look in game.
 * The hammer gets a purple enchantment shimmer, a dark pixel outline and a soft glow so it stays readable when the
 * icon is shown small. The Ascension Tome (banner only) is drawn exactly like the in-game item: the vanilla enchanted
 * book (read from the Minecraft jar given as 3rd argument, never copied into the repository), with the same purple
 * tint as assets/hammersenchantments/items/ascension_tome.json and the mod's golden overlay on top.
 * Run from the repository root (after a first Gradle build, which creates the Minecraft jar):
 *   java tools/DrawLogo.java src/main/resources/logo.png docs/banner.png build/moddev/artifacts/minecraft-patched-26.3.0.119-merged.jar
 */
public class DrawLogo {
    private static final String TEXTURES = "src/main/resources/assets/hammersenchantments/textures/item/";
    private static final Color HAMMER_GLOW = new Color(0xB070FF);
    private static final Color TOME_GLOW = new Color(0xFFD24A);

    public static void main(String[] args) throws Exception {
        BufferedImage hammer = enchanted(ImageIO.read(new File(TEXTURES + "diamond_destructor_hammer.png")));
        BufferedImage tome = inGameTome(args[2]);

        // ---- Square icon 512x512: the enchanted hammer alone, as big as possible
        BufferedImage icon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        background(g, 512, 512);
        stars(g, new int[][]{{70, 70, 3}, {150, 40, 2}, {40, 170, 2}, {470, 330, 3}, {420, 460, 2}, {330, 470, 2}, {470, 440, 2}});
        sprite(g, hammer, 28, 28, 28, HAMMER_GLOW);
        g.dispose();
        ImageIO.write(icon, "png", new File(args[0]));

        // ---- Banner 1200x300 for README / CurseForge description
        if (args.length > 1) {
            BufferedImage banner = new BufferedImage(1200, 300, BufferedImage.TYPE_INT_ARGB);
            Graphics2D b = banner.createGraphics();
            background(b, 1200, 300);
            stars(b, new int[][]{{250, 40, 2}, {330, 250, 2}, {420, 60, 1}, {560, 32, 2}, {700, 262, 2}, {820, 46, 1},
                    {930, 250, 2}, {990, 70, 2}, {1170, 40, 2}, {1160, 262, 1}, {30, 270, 1}});
            sprite(b, hammer, 14, 50, 12, HAMMER_GLOW);
            sprite(b, tome, 1046, 84, 8, TOME_GLOW);
            b.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            b.setFont(new Font("Segoe UI Black", Font.BOLD, 56));
            String title = "Hammers & Enchantments";
            int width = b.getFontMetrics().stringWidth(title);
            int x = (1200 - width) / 2;
            b.setColor(new Color(0x0B0418));
            b.drawString(title, x + 4, 158);
            b.setColor(new Color(0xFFD75E));
            b.drawString(title, x, 154);
            b.setFont(new Font("Segoe UI", Font.BOLD, 26));
            String subtitle = "3x3 to 5x5x5 hammers  -  44 vanilla+ enchantments  -  NeoForge";
            int sw = b.getFontMetrics().stringWidth(subtitle);
            b.setColor(new Color(0x0B0418));
            b.drawString(subtitle, (1200 - sw) / 2 + 2, 202);
            b.setColor(new Color(0xEFE4C8));
            b.drawString(subtitle, (1200 - sw) / 2, 200);
            b.dispose();
            new File(args[1]).getParentFile().mkdirs();
            ImageIO.write(banner, "png", new File(args[1]));
        }
    }

    /** Purple enchantment shimmer in diagonal bands, like the in-game glint. */
    private static BufferedImage enchanted(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                if ((p >>> 24) == 0) {
                    continue;
                }
                double k = 0.08 + 0.26 * Math.pow(0.5 + 0.5 * Math.sin((x - y) * 0.55), 2);
                int r = Math.min(255, ((p >> 16) & 255) + (int) (150 * k));
                int gr = Math.min(255, ((p >> 8) & 255) + (int) (70 * k));
                int bl = Math.min(255, (p & 255) + (int) (230 * k));
                out.setRGB(x, y, (p & 0xFF000000) | (r << 16) | (gr << 8) | bl);
            }
        }
        return out;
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
                    // In game the enchantment glint adds a purple shimmer on top: add it so the logo looks the same
                    int r = Math.min(255, ((b >> 16) & 255) * ((tint >> 16) & 255) / 255 + 0x9A * 45 / 100);
                    int gr = Math.min(255, ((b >> 8) & 255) * ((tint >> 8) & 255) / 255 + 0x55 * 45 / 100);
                    int bl = Math.min(255, (b & 255) * (tint & 255) / 255 + 0xE0 * 45 / 100);
                    out = (b & 0xFF000000) | (r << 16) | (gr << 8) | bl;
                }
                int o = overlay.getRGB(x, y);
                tome.setRGB(x, y, (o >>> 24) != 0 ? o : out);
            }
        }
        return tome;
    }

    /** Purple radial gradient with soft light rays. */
    private static void background(Graphics2D g, int w, int h) {
        float cx = w / 2f, cy = h * 0.45f;
        g.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), Math.max(w, h) * 0.78f, new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(0x6A3BC4), new Color(0x2C1559), new Color(0x0C0519)}));
        g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(190, 150, 255, 16));
        int length = 2 * Math.max(w, h);
        for (int i = 0; i < 12; i++) {
            double a0 = i * Math.PI / 6, a1 = a0 + Math.PI / 18;
            Polygon ray = new Polygon();
            ray.addPoint((int) cx, (int) cy);
            ray.addPoint((int) (cx + length * Math.cos(a0)), (int) (cy + length * Math.sin(a0)));
            ray.addPoint((int) (cx + length * Math.cos(a1)), (int) (cy + length * Math.sin(a1)));
            g.fillPolygon(ray);
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    /** Pixel 4-point stars, each {x, y, size}. */
    private static void stars(Graphics2D g, int[][] stars) {
        for (int[] s : stars) {
            int x = s[0], y = s[1], p = s[2] * 3;
            g.setColor(new Color(220, 200, 255, 120));
            g.fillRect(x - 2 * p, y, p, p);
            g.fillRect(x + 2 * p, y, p, p);
            g.fillRect(x, y - 2 * p, p, p);
            g.fillRect(x, y + 2 * p, p, p);
            g.setColor(new Color(255, 255, 255, 230));
            g.fillRect(x - p, y, 3 * p, p);
            g.fillRect(x, y - p, p, 3 * p);
        }
    }

    /** Soft glow, dark pixel outline, then the sprite itself (nearest-neighbour upscale so the pixel art stays crisp). */
    private static void sprite(Graphics2D g, BufferedImage sprite, int x0, int y0, int scale, Color glow) {
        int pad = 80;
        BufferedImage soft = new BufferedImage(sprite.getWidth() * scale + 2 * pad, sprite.getHeight() * scale + 2 * pad,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D m = soft.createGraphics();
        silhouette(m, sprite, pad, pad, scale, glow);
        m.dispose();
        for (int pass = 0; pass < 2; pass++) {
            soft = resize(resize(soft, soft.getWidth() / 10, soft.getHeight() / 10, RenderingHints.VALUE_INTERPOLATION_BILINEAR),
                    soft.getWidth(), soft.getHeight(), RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
        g.drawImage(soft, x0 - pad, y0 - pad, null);
        g.setComposite(AlphaComposite.SrcOver);

        Color dark = new Color(0x0B0418);
        int d = Math.max(6, scale * 2 / 5);
        for (int[] o : new int[][]{{-d, 0}, {d, 0}, {0, -d}, {0, d}, {-d, -d}, {d, d}, {-d, d}, {d, -d}}) {
            silhouette(g, sprite, x0 + o[0], y0 + o[1], scale, dark);
        }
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

    private static void silhouette(Graphics2D g, BufferedImage sprite, int x0, int y0, int scale, Color color) {
        g.setColor(color);
        for (int y = 0; y < sprite.getHeight(); y++) {
            for (int x = 0; x < sprite.getWidth(); x++) {
                if ((sprite.getRGB(x, y) >>> 24) != 0) {
                    g.fillRect(x0 + x * scale, y0 + y * scale, scale, scale);
                }
            }
        }
    }

    private static BufferedImage resize(BufferedImage src, int w, int h, Object interpolation) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
