package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Duration_valueOf_8_SBTest {

    @Test
    public void testValueOf() {
        // valid inputs – default (milliseconds), seconds and minutes with decimal values
        Duration dDefault = Duration.valueOf("10");
        assertEquals(10L, dDefault.getMilliseconds());

        Duration dSecond = Duration.valueOf("2second");
        assertEquals(2_000L, dSecond.getMilliseconds());

        Duration dMinute = Duration.valueOf("1.5minute");
        assertEquals(90_000L, dMinute.getMilliseconds());

        // unexpected unit should raise IllegalArgumentException
        try {
            Duration.valueOf("5week");
            fail("Expected IllegalArgumentException for unexpected unit");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("5week"));
        }

        // malformed string should raise IllegalArgumentException
        try {
            Duration.valueOf("not-a-number");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not-a-number"));
        }
    }
}
