package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // ----- valid inputs -------------------------------------------------
        // 10 seconds expressed in long form
        Duration dLong = Duration.valueOf("10 seconds");
        assertEquals("10 seconds should be 10 000 ms", 10_000L, dLong.getMilliseconds());

        // 10 seconds expressed in short form – should be equal to the long form
        Duration dShort = Duration.valueOf("10s");
        assertEquals("10s should be parsed to the same Duration as 10 seconds", dLong, dShort);

        // 5 minutes – verify conversion to milliseconds
        Duration dMinutes = Duration.valueOf("5 min");
        assertEquals("5 min should be 300 000 ms", 300_000L, dMinutes.getMilliseconds());

        // infinite – should return the singleton INFINITE instance
        Duration dInfinite = Duration.valueOf("infinite");
        assertSame("The string \"infinite\" must map to Duration.INFINITE", Duration.INFINITE, dInfinite);

        // ----- edge‑case / error handling -----------------------------------
        // null argument – should throw IllegalArgumentException
        try {
            Duration.valueOf(null);
            fail("Calling valueOf(null) must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // malformed string – should also throw IllegalArgumentException
        try {
            Duration.valueOf("not-a-duration");
            fail("Calling valueOf(\"not-a-duration\") must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
