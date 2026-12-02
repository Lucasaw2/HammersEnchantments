import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Builds the mod logo / CurseForge icon (square) and a wide banner from the mod's own item textures.
 * Run from the repository root:
 *   java tools/DrawLogo.java src/main/resources/logo.png docs/banner.png
 */
public class DrawLogo {
    private static final String TEXTURES = "src/main/resources/assets/hammersenchantments/textures/item/";

    public static void main(String[] args) throws Exception {
        BufferedImage hammer = ImageIO.read(new File(TEXTURES + "diamond_destructor_hammer.png"));
        BufferedImage tome = ImageIO.read(new File("docs/art/ascension_tome_logo.png"));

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
