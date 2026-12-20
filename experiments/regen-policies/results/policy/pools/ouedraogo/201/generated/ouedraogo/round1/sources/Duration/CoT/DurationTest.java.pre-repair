package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // -----------------------------------------------------------------------
    // List of public methods (including constructor) extracted from Duration
    // -----------------------------------------------------------------------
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

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorAndGetMilliseconds() {
        Duration d = new Duration(12345L);
        assertEquals(12345L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMilliseconds() {
        Duration d = Duration.buildByMilliseconds(1234.56);
        // cast to long truncates the decimal part
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void testBuildBySeconds() {
        Duration d = Duration.buildBySeconds(2.5);
        assertEquals(2500L, d.getMilliseconds()); // 2.5 * 1000
    }

    @Test
    public void testBuildByMinutes() {
        Duration d = Duration.buildByMinutes(1.5);
        assertEquals(90_000L, d.getMilliseconds()); // 1.5 * 60 * 1000
    }

    @Test
    public void testBuildByHours() {
        Duration d = Duration.buildByHours(0.5);
        assertEquals(1_800_000L, d.getMilliseconds()); // 0.5 * 60 * 60 * 1000
    }

    @Test
    public void testBuildByDays() {
        Duration d = Duration.buildByDays(1.2);
        // 1.2 * 24 * 60 * 60 * 1000 = 103,680,000
        assertEquals(103_680_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    @Test
    public void testToStringMilliseconds() {
        Duration d = new Duration(750L);
        assertEquals("750 milliseconds", d.toString());
    }

    @Test
    public void testToStringSeconds() {
        Duration d = new Duration(1_500L); // 1.5 seconds -> integer division gives 1 second
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringMinutes() {
        Duration d = new Duration(120_000L); // exactly 2 minutes
        assertEquals("2 minutes", d.toString());
    }

    @Test
    public void testToStringHours() {
        Duration d = new Duration(10_800_000L); // exactly 3 hours
        assertEquals("3 hours", d.toString());
    }

    // -----------------------------------------------------------------------
    // valueOf – normal cases (different units, case‑insensitivity, decimals)
    // -----------------------------------------------------------------------

    @Test
    public void testValueOfMillisecondsNoUnit() {
        Duration d = Duration.valueOf("1234");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsWithUnit() {
        Duration d1 = Duration.valueOf("1234 milli");
        Duration d2 = Duration.valueOf("1234 milliseconds");
        Duration d3 = Duration.valueOf("1234 millisecond"); // singular
        assertEquals(1234L, d1.getMilliseconds());
        assertEquals(1234L, d2.getMilliseconds());
        assertEquals(1234L, d3.getMilliseconds());
    }

    @Test
    public void testValueOfSeconds() {
        Duration d = Duration.valueOf("2.5 seconds");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testValueOfSecondsCaseInsensitive() {
        Duration d = Duration.valueOf("2.5 SECONDS");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testValueOfSecondsSingular() {
        Duration d = Duration.valueOf("1 second");
        assertEquals(1000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMinutes() {
        Duration d = Duration.valueOf("1 minute");
        assertEquals(60_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMinutesPlural() {
        Duration d = Duration.valueOf("5 minutes");
        assertEquals(300_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfHours() {
        Duration d = Duration.valueOf("0.5 hour");
        assertEquals(1_800_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfHoursPlural() {
        Duration d = Duration.valueOf("3 hours");
        assertEquals(10_800_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfDays() {
        Duration d = Duration.valueOf("1 day");
        assertEquals(86_400_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfDaysPlural() {
        Duration d = Duration.valueOf("2 days");
        assertEquals(172_800_000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfDecimalNoUnit() {
        Duration d = Duration.valueOf("123.456");
        assertEquals(123L, d.getMilliseconds()); // truncates decimal part
    }

    // -----------------------------------------------------------------------
    // Edge cases & exception handling for valueOf
    // -----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfNullString() {
        Duration.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyString() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidFormat() {
        Duration.valueOf("not a number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfUnknownUnit() {
        Duration.valueOf("10 weeks");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfTrailingGarbage() {
        Duration.valueOf("10 seconds extra");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfLeadingSpaces() {
        Duration.valueOf("   5 minutes");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfTrailingSpaces() {
        Duration.valueOf("5 minutes   ");
    }

    @Test
    public void testValueOfNegativeNumber() {
        Duration d = Duration.valueOf("-5 seconds");
        assertEquals(-5_000L, d.getMilliseconds());
    }

    // -----------------------------------------------------------------------
    // Edge cases for builder methods (overflow, extreme values)
    // -----------------------------------------------------------------------

    @Test
    public void testBuildByDaysOverflow() {
        // Double.MAX_VALUE multiplied by the coefficient will overflow to Long.MAX_VALUE
        Duration d = Duration.buildByDays(Double.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    @Test
    public void testBuildByMillisecondsNegative() {
        Duration d = Duration.buildByMilliseconds(-123.9);
        assertEquals(-123L, d.getMilliseconds());
    }

    @Test
    public void testToStringVeryLargeDuration() {
        Duration d = Duration.buildUnbounded(); // Long.MAX_VALUE milliseconds
        // toString will convert it to hours (integer division)
        long expectedHours = Long.MAX_VALUE / Duration.HOURS_COEFFICIENT;
        assertThat(d.toString(), endsWith(" hours"));
        assertTrue(d.toString().startsWith(Long.toString(expectedHours)));
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks for toString thresholds
    // -----------------------------------------------------------------------

    @Test
    public void testToStringJustBelowSecond() {
        Duration d = new Duration(999L);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneSecond() {
        Duration d = new Duration(1000L);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringJustBelowMinute() {
        Duration d = new Duration(59_999L);
        assertEquals("59 seconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneMinute() {
        Duration d = new Duration(60_000L);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringJustBelowHour() {
        Duration d = new Duration(3_599_999L);
        assertEquals("59 minutes", d.toString());
    }

    @Test
    public void testToStringExactlyOneHour() {
        Duration d = new Duration(3_600_000L);
        assertEquals("1 hours", d.toString());
    }
}
