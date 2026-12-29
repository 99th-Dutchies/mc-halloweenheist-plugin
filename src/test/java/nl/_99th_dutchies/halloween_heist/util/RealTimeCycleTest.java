package nl._99th_dutchies.halloween_heist.util;

import org.bukkit.Difficulty;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RealTimeCycleTest {
    private final RealTimeCycle cycle = new RealTimeCycle(null);
    // Default config: sunrise 7:30 (450 min), sunset 17:07 (1027 min)
    private static final double SUNRISE_H = 450 / 60.0;
    private static final double SUNSET_H = 1027 / 60.0;

    @Test
    void sunriseMapsToDawn() {
        assertEquals(23000, cycle.mapToRealtime(450 * 60, SUNRISE_H, SUNSET_H));
    }

    @Test
    void sunsetMapsToDusk() {
        assertEquals(12000, cycle.mapToRealtime(1027 * 60, SUNRISE_H, SUNSET_H));
    }

    @Test
    void midnightMapsToMinecraftMidnight() {
        assertEquals(18000, cycle.mapToRealtime(0, SUNRISE_H, SUNSET_H));
    }

    @Test
    void difficultyIsHardBeforeSunsetAndEasyAfter() {
        assertEquals(Difficulty.HARD, cycle.difficultyCheck(12 * 60, 1027));
        assertEquals(Difficulty.EASY, cycle.difficultyCheck(20 * 60, 1027));
    }
}
