package nl._99th_dutchies.halloween_heist.util;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HandcuffManagerTest {
    private static final double DELTA = 1e-9;

    @Test
    void noPullWithinMaxDistance() {
        Vector pull = HandcuffManager.pullVector(new Vector(0, 64, 0), new Vector(4, 64, 3), 5);
        assertEquals(0, pull.length(), DELTA);
    }

    @Test
    void pullsTowardsPartnerJustBeyondMaxDistance() {
        Vector pull = HandcuffManager.pullVector(new Vector(0, 64, 0), new Vector(6, 64, 0), 5);
        assertEquals(0.4, pull.getX(), DELTA);
        assertEquals(0, pull.getY(), DELTA);
        assertEquals(0, pull.getZ(), DELTA);
    }

    @Test
    void ignoresHeightDifference() {
        Vector pull = HandcuffManager.pullVector(new Vector(0, 64, 0), new Vector(0, 80, 6), 5);
        assertEquals(0, pull.getY(), DELTA);
        assertEquals(0.4, pull.getZ(), DELTA);
    }

    @Test
    void pullIsCapped() {
        Vector pull = HandcuffManager.pullVector(new Vector(0, 64, 0), new Vector(-100, 64, 0), 5);
        assertEquals(-1.0, pull.getX(), DELTA);
    }
}
