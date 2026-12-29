package nl._99th_dutchies.halloween_heist.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandTradeTest {
    @Test
    void acceptsPositiveAmounts() {
        assertEquals(1, CommandTrade.parseAmount("1"));
        assertEquals(5, CommandTrade.parseAmount("5"));
    }

    @Test
    void rejectsZeroNegativeAndGarbage() {
        assertEquals(-1, CommandTrade.parseAmount("0"));
        assertEquals(-1, CommandTrade.parseAmount("-100"));
        assertEquals(-1, CommandTrade.parseAmount("abc"));
        assertEquals(-1, CommandTrade.parseAmount("99999999999"));
    }

    @Test
    void rejectsAmountsAboveCap() {
        assertEquals(-1, CommandTrade.parseAmount(String.valueOf(CommandTrade.MAX_AMOUNT + 1)));
    }
}
