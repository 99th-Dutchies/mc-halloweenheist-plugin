package nl._99th_dutchies.halloween_heist.season;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Season7Test {
    @Test
    void noGemsAtStart() {
        assertEquals(0, Season7.gemCount(0));
        assertFalse(Season7.hasAllGems(0));
    }

    @Test
    void addingGemsCountsEachOnce() {
        int gems = Season7.addGem(0, 2);
        gems = Season7.addGem(gems, 2);
        assertEquals(1, Season7.gemCount(gems));

        gems = Season7.addGem(gems, 1);
        assertEquals(2, Season7.gemCount(gems));
        assertFalse(Season7.hasAllGems(gems));
    }

    @Test
    void allThreeGemsWin() {
        int gems = Season7.addGem(Season7.addGem(Season7.addGem(0, 1), 2), 3);
        assertEquals(3, Season7.gemCount(gems));
        assertTrue(Season7.hasAllGems(gems));
    }
}
