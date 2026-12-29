package nl._99th_dutchies.halloween_heist.season;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HintGeneratorTest {
    @Test
    void undergroundOrSurface() {
        assertEquals("The tube ended up underground.", HintGenerator.hint(1, 10, 30, 10, 70, "PLAINS"));
        assertEquals("The tube ended up near the surface.", HintGenerator.hint(1, 10, 69, 10, 70, "PLAINS"));
    }

    @Test
    void biomeIsReadable() {
        assertEquals("The tube is in a dark forest biome.", HintGenerator.hint(2, 0, 0, 0, 0, "DARK_FOREST"));
    }

    @Test
    void compassFollowsMinecraftAxes() {
        assertEquals("north", HintGenerator.compass(0, -100));
        assertEquals("east", HintGenerator.compass(100, 0));
        assertEquals("south", HintGenerator.compass(0, 100));
        assertEquals("west", HintGenerator.compass(-100, 0));
        assertEquals("north-east", HintGenerator.compass(100, -100));
        assertEquals("south-west", HintGenerator.compass(-100, 100));
    }

    @Test
    void distanceBand() {
        assertEquals("The tube is between 200 and 300 blocks from spawn.", HintGenerator.hint(4, 180, 0, 160, 0, "PLAINS"));
    }

    @Test
    void getsMorePrecise() {
        assertEquals("The tube is within 100 blocks of X:200 Z:-300.", HintGenerator.hint(5, 230, 0, -270, 0, "PLAINS"));
        assertEquals("The tube is within 25 blocks of X:225 Z:-275.", HintGenerator.hint(7, 230, 0, -270, 0, "PLAINS"));
        assertEquals("The tube is within 10 blocks of X:230 Z:-270, at about Y:45.", HintGenerator.hint(8, 230, 43, -270, 0, "PLAINS"));
    }

    @Test
    void levelIsClamped() {
        assertEquals(HintGenerator.hint(8, 1, 2, 3, 4, "PLAINS"), HintGenerator.hint(99, 1, 2, 3, 4, "PLAINS"));
        assertEquals(HintGenerator.hint(1, 1, 2, 3, 4, "PLAINS"), HintGenerator.hint(0, 1, 2, 3, 4, "PLAINS"));
    }
}
