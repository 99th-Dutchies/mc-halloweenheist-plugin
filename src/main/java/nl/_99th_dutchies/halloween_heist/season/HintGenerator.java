package nl._99th_dutchies.halloween_heist.season;

import java.util.Locale;

/** Generates Terry's hints for Season 8, from vague (1) to precise (HINT_COUNT). Pure logic, no Bukkit. */
public final class HintGenerator {
    public static final int HINT_COUNT = 8;
    private static final String[] COMPASS = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};

    private HintGenerator() {
    }

    /**
     * @param level    1..HINT_COUNT; higher is more precise (clamped)
     * @param surfaceY highest block Y at x/z
     * @param biome    Bukkit biome name, e.g. DARK_FOREST
     */
    public static String hint(int level, int x, int y, int z, int surfaceY, String biome) {
        switch (Math.max(1, Math.min(level, HINT_COUNT))) {
            case 1:
                return y < surfaceY - 3 ? "The tube ended up underground." : "The tube ended up near the surface.";
            case 2:
                return "The tube is in a " + biome.toLowerCase(Locale.ROOT).replace('_', ' ') + " biome.";
            case 3:
                return "The tube is " + compass(x, z) + " of spawn.";
            case 4: {
                int lower = (int) (Math.floor(Math.sqrt((double) x * x + (double) z * z) / 100) * 100);
                return "The tube is between " + lower + " and " + (lower + 100) + " blocks from spawn.";
            }
            case 5:
                return near(100, x, z) + ".";
            case 6:
                return near(50, x, z) + ".";
            case 7:
                return near(25, x, z) + ".";
            default:
                return near(10, x, z) + ", at about Y:" + roundTo(y, 5) + ".";
        }
    }

    /** 8-way compass direction from spawn (0,0); -Z is north, +X is east. */
    static String compass(int x, int z) {
        if (x == 0 && z == 0) {
            return "right at";
        }
        double degrees = Math.toDegrees(Math.atan2(x, -z)); // 0 = north, 90 = east
        int sector = (int) Math.floorMod(Math.round(degrees / 45), 8);
        return COMPASS[sector];
    }

    private static String near(int radius, int x, int z) {
        return "The tube is within " + radius + " blocks of X:" + roundTo(x, radius) + " Z:" + roundTo(z, radius);
    }

    static int roundTo(int value, int step) {
        return Math.round(value / (float) step) * step;
    }
}
