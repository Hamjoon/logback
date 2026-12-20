package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Duration_valueOf_8_SBTest {

    @Test
    public void testValueOf() {
        // ----- valid inputs -------------------------------------------------
        Duration d1 = Duration.valueOf("123");               // default = milliseconds
        assertEquals(123L, d1.getMilliseconds());

        Duration d2 = Duration.valueOf("2 seconds");        // seconds
        assertEquals(2_000L, d2.getMilliseconds());

        Duration d3 = Duration.valueOf("1.5 minute");       // minutes with decimal
        assertEquals(90_000L, d3.getMilliseconds());

        Duration d4 = Duration.valueOf("3 HOUR");           // case‑insensitive hour
        assertEquals(3L * 60 * 60 * 1000, d4.getMilliseconds());

        // ----- unknown unit -------------------------------------------------
        try {
            Duration.valueOf("5 weeks");
            fail("Expected IllegalArgumentException for unknown unit");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("weeks"));
        }

        // ----- malformed string ---------------------------------------------
        try {
            Duration.valueOf("not-a-duration");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not-a-duration"));
        }
    }
}
