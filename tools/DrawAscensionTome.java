import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

/**
 * Draws the 16x16 Ascension Tome texture (original pixel art for this mod).
 * Run: java tools/DrawAscensionTome.java src/main/resources/assets/hammersenchantments/textures/item/ascension_tome.png
 */
public class DrawAscensionTome {
    // . transparent, O outline, S spine, C cover, H cover highlight, D cover shadow,
    // P pages, L page line, G gold trim, A gold arrow, W arrow glow
    private static final String[] PIXELS = {
            "................",
            "...OOOOOOOOOOO..",
            "..OSGHHHHHHHGPO.",
            "..OSHHHHWHHHCPO.",
            "..OSHHHWAWHCCLO.",
            "..OSHHWAAAWCCPO.",
            "..OSHWAAAAAWCLO.",
            "..OSCCCWAWCCCPO.",
            "..OSCCCWAWCCCLO.",
            "..OSCCCWAWCCDPO.",
            "..OSCCCWAWCDDLO.",
            "..OSCCCCWCCDDPO.",
            "..OSGCCCCCDDGLO.",
            "..OSSSSSSSSSSPO.",
            "...OOOOOOOOOOO..",
            "................",
    };

    private static final Map<Character, Integer> COLORS = Map.ofEntries(
            Map.entry('O', 0xFF1C0F3A),
            Map.entry('S', 0xFF2E1660),
            Map.entry('C', 0xFF5B2FA0),
            Map.entry('H', 0xFF7A4FC9),
            Map.entry('D', 0xFF45237D),
            Map.entry('P', 0xFFEFE4C8),
            Map.entry('L', 0xFFC9B98F),
            Map.entry('G', 0xFFE0A93A),
            Map.entry('A', 0xFFFFD75E),
            Map.entry('W', 0xFFFFF2A8)
    );

    public static void main(String[] args) throws Exception {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char c = PIXELS[y].charAt(x);
                image.setRGB(x, y, c == '.' ? 0 : COLORS.get(c));
            }
        }
        File out = new File(args[0]);
        out.getParentFile().mkdirs();
        ImageIO.write(image, "png", out);
        // A big preview for humans (x16)
        if (args.length > 1) {
            BufferedImage big = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 256; y++) {
                for (int x = 0; x < 256; x++) {
                    big.setRGB(x, y, image.getRGB(x / 16, y / 16));
                }
            }
            ImageIO.write(big, "png", new File(args[1]));
        }
    }
}
