package nl._99th_dutchies.halloween_heist.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeHelperTest {
    @Test
    void secondsOnly() {
        assertEquals("59 seconds", TimeHelper.secondsToTime(59));
        assertEquals("1 second", TimeHelper.secondsToTime(1));
    }

    @Test
    void exactlyOneMinute() {
        assertEquals("1 minute, 0 seconds", TimeHelper.secondsToTime(60));
    }

    @Test
    void exactlyOneHour() {
        assertEquals("1 hour, 0 minutes, 0 seconds", TimeHelper.secondsToTime(3600));
    }

    @Test
    void hoursAndMinutes() {
        assertEquals("2 hours, 5 minutes, 3 seconds", TimeHelper.secondsToTime(2 * 3600 + 5 * 60 + 3));
    }
}
