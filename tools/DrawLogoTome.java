import javax.imageio.ImageIO;
import java.awt.*;

import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Original 16x16 drawing of the Ascension Tome for the logo and banner, in the same spirit as the in-game item
 * (a tilted enchanted-style book, purple, golden arrow), drawn from simple shapes: no game texture is used.
 * Run: java tools/DrawLogoTome.java docs/art/ascension_tome_logo.png [preview.png]
 */
public class DrawLogoTome {
    private static final Color OUTLINE = new Color(0x1C0F3A);
    private static final Color PAGES = new Color(0xD9CCF5);
    private static final Color PAGE_LINE = new Color(0xA995D6);
    private static final Color COVER = new Color(0x6A3FB5);
    private static final Color COVER_LIGHT = new Color(0x8C62D9);
    private static final Color SPINE = new Color(0x4A2785);
    private static final Color RIBBON = new Color(0xC23A6B);

    public static void main(String[] args) throws Exception {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        // Tilted book: pages strip under the bottom edges, then the front cover parallelogram
        g.setColor(PAGES);
        g.fill(poly(new double[][]{{6, 12}, {15, 6}, {15, 8.6}, {6, 14.6}, {1, 10.6}, {1, 8}}));
        g.setColor(COVER);
        g.fill(poly(new double[][]{{1, 8}, {10, 2}, {15, 6}, {6, 12}}));
        g.dispose();

        // Shading: light towards the top corner, darker towards the bottom, page lines, spine
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = img.getRGB(x, y);
                if (c == COVER.getRGB() && y < 5) {
                    img.setRGB(x, y, COVER_LIGHT.getRGB());
                } else if (c == COVER.getRGB() && 2 * y - x > 10) {
                    img.setRGB(x, y, SPINE.getRGB());
                } else if (c == PAGES.getRGB() && y % 2 == 0) {
                    img.setRGB(x, y, PAGE_LINE.getRGB());
                }
            }
        }
        // 1-pixel outline around the whole book
        BufferedImage copy = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        copy.setData(img.getData());
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                if ((copy.getRGB(x, y) >>> 24) == 0 && touches(copy, x, y)) {
                    img.setRGB(x, y, OUTLINE.getRGB());
                }
            }
        }
        // Gold corners and ribbon
        set(img, 10, 3, new Color(0xE0A93A));
        set(img, 14, 6, new Color(0xE0A93A));
        for (int i = 0; i < 3; i++) {
            set(img, 4 + i, 11 + i, RIBBON);
        }

        // Golden up-arrow and sparkles (same overlay idea as in game)
        String[] overlay = {
                "...............S",
                "..............SW",
                "..S............S",
                ".SWS............",
                "..S.....W.......",
                ".......AWA......",
                "......AAWAA.....",
                "......DDADD.....",
                ".......DAD......",
                ".......DAD......",
                "................",
                "................",
                "................",
                "................",
                "................",
                "................",
        };
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                switch (overlay[y].charAt(x)) {
                    case 'A' -> set(img, x, y, new Color(0xFFC83D));
                    case 'W' -> set(img, x, y, new Color(0xFFF6C0));
                    case 'S' -> set(img, x, y, new Color(0xFFE680));
                    case 'D' -> set(img, x, y, new Color(0x9C6A12));
                    default -> {
                    }
                }
            }
        }

        ImageIO.write(img, "png", new File(args[0]));
        if (args.length > 1) {
            BufferedImage big = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 256; y++) {
                for (int x = 0; x < 256; x++) {
                    int c = img.getRGB(x / 16, y / 16);
                    big.setRGB(x, y, (c >>> 24) == 0 ? (((x / 16 + y / 16) % 2 == 0) ? 0xFF3A3A3A : 0xFF2A2A2A) : c);
                }
            }
            ImageIO.write(big, "png", new File(args[1]));
        }
    }

    private static Shape poly(double[][] points) {
        java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
        path.moveTo(points[0][0] + 0.5, points[0][1] + 0.5);
        for (int i = 1; i < points.length; i++) {
            path.lineTo(points[i][0] + 0.5, points[i][1] + 0.5);
        }
        path.closePath();
        return path;
    }

    private static boolean touches(BufferedImage img, int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && ny >= 0 && nx < 16 && ny < 16 && (img.getRGB(nx, ny) >>> 24) != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void set(BufferedImage img, int x, int y, Color color) {
        if (x >= 0 && y >= 0 && x < 16 && y < 16) {
            img.setRGB(x, y, color.getRGB());
        }
    }
}
