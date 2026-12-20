package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // ------------------------------------------------------------------------
    // 1. List of public methods (signatures)
    // ------------------------------------------------------------------------
    // public Duration(long millis)
    // public static Duration buildByMilliseconds(double value)
    // public static Duration buildBySeconds(double value)
    // public static Duration buildByMinutes(double value)
    // public static Duration buildByHours(double value)
    // public static Duration buildByDays(double value)
    // public static Duration buildUnbounded()
    // public long getMilliseconds()
    // public static Duration valueOf(String durationStr)
    // public String toString()

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorAndGetter() {
        Duration d = new Duration(12345L);
        assertEquals(12345L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMilliseconds() {
        Duration d = Duration.buildByMilliseconds(1234.56);
        assertEquals(1234L, d.getMilliseconds()); // truncates fractional part
    }

    @Test
    public void testBuildBySeconds() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds => 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMinutes() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes => 72,000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByHours() {
        Duration d = Duration.buildByHours(0.5); // half hour => 30 min => 1,800,000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByDays() {
        Duration d = Duration.buildByDays(1.0); // 1 day => 86,400,000 ms
        assertEquals(86400000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    @Test
    public void testToStringMilliseconds() {
        Duration d = new Duration(999L);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToStringSeconds() {
        Duration d = new Duration(5000L); // 5 seconds
        assertEquals("5 seconds", d.toString());
    }

    @Test
    public void testToStringMinutes() {
        Duration d = new Duration(3 * Duration.MINUTES_COEFFICIENT); // 3 minutes
        assertEquals("3 minutes", d.toString());
    }

    @Test
    public void testToStringHours() {
        Duration d = new Duration(2 * Duration.HOURS_COEFFICIENT); // 2 hours
        assertEquals("2 hours", d.toString());
    }

    @Test
    public void testValueOfMillisecondsNoUnit() {
        Duration d = Duration.valueOf("1234");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsExplicit() {
        Duration d = Duration.valueOf("12.34 milli");
        assertEquals(12L, d.getMilliseconds()); // truncates fractional part
    }

    @Test
    public void testValueOfSeconds() {
        Duration d = Duration.valueOf("2.5 seconds");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMinutes() {
        Duration d = Duration.valueOf("1.5 minute");
        assertEquals(90000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfHours() {
        Duration d = Duration.valueOf("0.5 hour");
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfDays() {
        Duration d = Duration.valueOf("1 day");
        assertEquals(86400000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfCaseInsensitiveAndWhitespace() {
        Duration d = Duration.valueOf("  3   HoUrS  ");
        assertEquals(3 * Duration.HOURS_COEFFICIENT, d.getMilliseconds());
    }

    // ------------------------------------------------------------------------
    // 3. Edge cases & exception handling
    // ------------------------------------------------------------------------

    @Test
    public void testZeroDuration() {
        Duration d = Duration.valueOf("0");
        assertEquals(0L, d.getMilliseconds());
        assertEquals("0 milliseconds", d.toString());
    }

    @Test
    public void testNegativeDuration() {
        Duration d = Duration.valueOf("-5 seconds");
        assertEquals(-5000L, d.getMilliseconds());
        // toString for negative values follows the same branching logic
        assertEquals("-5 seconds", d.toString());
    }

    @Test
    public void testLargeDoubleOverflowInBuildByDays() {
        // Use a double that when multiplied exceeds Long.MAX_VALUE
        double huge = (Double.MAX_VALUE / Duration.DAYS_COEFFICIENT) + 1;
        Duration d = Duration.buildByDays(huge);
        // According to Java casting rules, this should clamp to Long.MAX_VALUE
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    @Test
    public void testValueOfInvalidFormatThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("123 abc"));
    }

    @Test
    public void testValueOfEmptyStringThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(""));
    }

    @Test
    public void testValueOfNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Duration.valueOf(null));
    }

    @Test
    public void testValueOfUnsupportedUnitThrowsIllegalArgumentException() {
        // The regex does not accept "weeks", so it should fail the pattern match
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("2 weeks"));
    }

    @Test
    public void testToStringBoundarySeconds() {
        // Exactly one second
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringBoundaryMinutes() {
        // Exactly one minute
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringBoundaryHours() {
        // Exactly one hour
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
    }

    // Helper for JUnit 4 compatibility (assertThrows is from JUnit 4.13+)
    private static <T extends Throwable> void assertThrows(Class<T> expectedType, Runnable executable) {
        try {
            executable.run();
            fail("Expected exception of type " + expectedType.getName() + " but none was thrown.");
        } catch (Throwable actualThrown) {
            if (!expectedType.isInstance(actualThrown)) {
                String msg = String.format("Expected exception of type %s but got %s",
                        expectedType.getName(), actualThrown.getClass().getName());
                fail(msg);
            }
            // exception is of expected type – test passes
        }
    }
}
