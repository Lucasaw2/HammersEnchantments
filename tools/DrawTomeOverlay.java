import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

/**
 * Draws the Ascension Tome overlay (original pixel art for this mod): a golden up-arrow on the cover and
 * a few sparkles. In game it is layered on top of the vanilla enchanted book texture (referenced by the
 * item model, never copied into the mod), which is recoloured with a tint.
 *
 * Run: java tools/DrawTomeOverlay.java src/main/resources/assets/hammersenchantments/textures/item/ascension_tome_overlay.png
 * Optional preview: ... <out> <vanilla enchanted_book.png> <preview.png> <tint RRGGBB>...
 */
public class DrawTomeOverlay {
    // A gold, W light glow, S sparkle, D dark gold outline
    private static final String[] PIXELS = {
            ".............S..",
            "............SWS.",
            "..S......W...S..",
            ".SWS....AWA.....",
            "..S....AAWAA....",
            ".......DDADD....",
            "........DAD.....",
            "........DAD.....",
            "...............S",
            "..............SW",
            "...............S",
            "................",
            "................",
            "................",
            "................",
            "................",
    };

    private static final Map<Character, Integer> COLORS = Map.of(
            'A', 0xFFFFC83D,
            'W', 0xFFFFF6C0,
            'S', 0xFFFFE680,
            'D', 0xFF9C6A12
    );

    public static void main(String[] args) throws Exception {
        BufferedImage overlay = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char c = PIXELS[y].charAt(x);
                overlay.setRGB(x, y, c == '.' ? 0 : COLORS.get(c));
            }
        }
        ImageIO.write(overlay, "png", new File(args[0]));

        if (args.length >= 4) {
            BufferedImage book = ImageIO.read(new File(args[1]));
            int count = args.length - 3;
            BufferedImage preview = new BufferedImage(16 * 16 * count + 16 * (count - 1), 256, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < count; i++) {
                int tint = Integer.parseInt(args[3 + i], 16);
                for (int y = 0; y < 256; y++) {
                    for (int x = 0; x < 256; x++) {
                        int px = x / 16;
                        int py = y / 16;
                        int out = ((px + py) % 2 == 0) ? 0xFF3A3A3A : 0xFF2A2A2A;
                        int b = book.getRGB(px, py);
                        if ((b >>> 24) != 0) {
                            out = 0xFF000000 | mul((b >> 16) & 255, (tint >> 16) & 255) << 16 | mul((b >> 8) & 255, (tint >> 8) & 255) << 8 | mul(b & 255, tint & 255);
                        }
                        int o = overlay.getRGB(px, py);
                        if ((o >>> 24) != 0) {
                            out = o;
                        }
                        preview.setRGB(i * 272 + x, y, out);
                    }
                }
            }
            ImageIO.write(preview, "png", new File(args[2]));
        }
    }

    private static int mul(int a, int b) {
        return a * b / 255;
    }
}
