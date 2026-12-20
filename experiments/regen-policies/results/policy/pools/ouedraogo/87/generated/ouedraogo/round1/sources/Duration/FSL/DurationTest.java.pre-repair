package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // ----------------------------------------------------------------------
    // Factory methods – basic arithmetic verification
    // ----------------------------------------------------------------------
    @Test
    public void testBuildByMillisecondsTruncatesFraction() {
        Duration d = Duration.buildByMilliseconds(123.987);
        assertEquals(123L, d.getMilliseconds());
    }

    @Test
    public void testBuildBySecondsConvertsCorrectly() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds -> 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMinutesConvertsCorrectly() {
        Duration d = Duration.buildByMinutes(1.5); // 1.5 minutes -> 90_000 ms
        assertEquals(90_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByHoursConvertsCorrectly() {
        Duration d = Duration.buildByHours(0.5); // half hour -> 1_800_000 ms
        assertEquals(1_800_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByDaysConvertsCorrectly() {
        Duration d = Duration.buildByDays(1.25); // 1.25 days -> 108_000_000 ms
        assertEquals(108_000_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnboundedReturnsLongMaxValue() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    // ----------------------------------------------------------------------
    // valueOf – parsing of valid strings
    // ----------------------------------------------------------------------
    @Test
    public void testValueOfWithoutUnitAssumesMilliseconds() {
        Duration d = Duration.valueOf("12345");
        assertEquals(12_345L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsVariousSpelling() {
        assertEquals(500L, Duration.valueOf("500 milli").getMilliseconds());
        assertEquals(500L, Duration.valueOf("500 millisecond").getMilliseconds());
        assertEquals(500L, Duration.valueOf("500 milliseconds").getMilliseconds());
    }

    @Test
    public void testValueOfSecondsVariousSpellingAndCase() {
        assertEquals(2_000L, Duration.valueOf("2 second").getMilliseconds());
        assertEquals(2_000L, Duration.valueOf("2 seconds").getMilliseconds());
        assertEquals(2_000L, Duration.valueOf("2 SECONDS").getMilliseconds());
        assertEquals(2_000L, Duration.valueOf("2 SeCoNdE").getMilliseconds()); // French “seconde”
    }

    @Test
    public void testValueOfMinutes() {
        assertEquals(120_000L, Duration.valueOf("2 minute").getMilliseconds());
        assertEquals(120_000L, Duration.valueOf("2 minutes").getMilliseconds());
    }

    @Test
    public void testValueOfHours() {
        assertEquals(3_600_000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(7_200_000L, Duration.valueOf("2 hours").getMilliseconds());
    }

    @Test
    public void testValueOfDays() {
        assertEquals(86_400_000L, Duration.valueOf("1 day").getMilliseconds());
        assertEquals(172_800_000L, Duration.valueOf("2 days").getMilliseconds());
    }

    @Test
    public void testValueOfDecimalNumbers() {
        // 2.5 seconds -> 2500 ms
        assertEquals(2_500L, Duration.valueOf("2.5 second").getMilliseconds());
        // 1.75 minutes -> 105_000 ms
        assertEquals(105_000L, Duration.valueOf("1.75 minutes").getMilliseconds());
    }

    @Test
    public void testValueOfWithWhitespaceBetweenNumberAndUnit() {
        assertEquals(5_000L, Duration.valueOf("5    seconds").getMilliseconds());
        assertEquals(5_000L, Duration.valueOf("5\tseconds").getMilliseconds()); // tab is also whitespace
    }

    // ----------------------------------------------------------------------
    // valueOf – illegal inputs
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyStringThrows() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfUnknownUnitThrows() {
        Duration.valueOf("10 lightyears");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfNonNumericThrows() {
        Duration.valueOf("abc seconds");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfTrailingGarbageThrows() {
        Duration.valueOf("10 seconds extra");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfLeadingWhitespaceThrows() {
        Duration.valueOf("   10 seconds");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfTrailingWhitespaceThrows() {
        Duration.valueOf("10 seconds   ");
    }

    // ----------------------------------------------------------------------
    // toString – representation based on magnitude
    // ----------------------------------------------------------------------
    @Test
    public void testToStringMillisecondsBelowOneSecond() {
        Duration d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneSecond() {
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringMultipleSeconds() {
        Duration d = new Duration(59_999); // 59 seconds (integer division)
        assertEquals("59 seconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneMinute() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringMultipleMinutes() {
        Duration d = new Duration(5 * Duration.MINUTES_COEFFICIENT + 30_000); // 5 minutes + 30 seconds -> 5 minutes (truncated)
        assertEquals("5 minutes", d.toString());
    }

    @Test
    public void testToStringExactlyOneHour() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void testToStringMultipleHours() {
        Duration d = new Duration(48 * Duration.HOURS_COEFFICIENT);
        assertEquals("48 hours", d.toString());
    }

    @Test
    public void testToStringNegativeDuration() {
        Duration d = new Duration(-5);
        assertEquals("-5 milliseconds", d.toString());
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks
    // ----------------------------------------------------------------------
    @Test
    public void testGetMillisecondsMatchesInternalState() {
        Duration d = new Duration(123456L);
        assertEquals(123456L, d.getMilliseconds());
    }

    @Test
    public void testValueOfPluralAndSingularFormsAreEquivalent() {
        Duration singular = Duration.valueOf("1 day");
        Duration plural = Duration.valueOf("1 days");
        assertEquals(singular.getMilliseconds(), plural.getMilliseconds());
    }

    @Test
    public void testValueOfCaseInsensitiveParsing() {
        Duration upper = Duration.valueOf("10 HOURS");
        Duration mixed = Duration.valueOf("10 HoUrS");
        assertEquals(upper.getMilliseconds(), mixed.getMilliseconds());
    }

    @Test
    public void testValueOfZeroIsHandledCorrectly() {
        Duration d = Duration.valueOf("0");
        assertEquals(0L, d.getMilliseconds());
        assertEquals("0 milliseconds", d.toString());
    }

    @Test
    public void testValueOfDecimalZeroFraction() {
        Duration d = Duration.valueOf("0.0 seconds");
        assertEquals(0L, d.getMilliseconds());
        assertEquals("0 milliseconds", d.toString());
    }

    @Test
    public void testValueOfLargeNumberDoesNotOverflowWhenConverted() {
        // 2^30 seconds -> 2^30 * 1000 ms fits into long (2^40)
        long seconds = 1L << 30;
        Duration d = Duration.valueOf(seconds + " seconds");
        long expected = seconds * Duration.SECONDS_COEFFICIENT;
        assertEquals(expected, d.getMilliseconds());
    }
}
