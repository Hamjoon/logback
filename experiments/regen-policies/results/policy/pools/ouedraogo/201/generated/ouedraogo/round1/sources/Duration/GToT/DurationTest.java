package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for the public constructor and getMilliseconds()                */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorShouldStoreGivenMilliseconds() {
        long value = 12345L;
        Duration d = new Duration(value);
        assertEquals(value, d.getMilliseconds());
    }

    @Test
    public void constructorShouldAcceptNegativeValues() {
        long value = -500L;
        Duration d = new Duration(value);
        assertEquals(value, d.getMilliseconds());
    }

    @Test
    public void constructorShouldAcceptZero() {
        Duration d = new Duration(0L);
        assertEquals(0L, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the static builder methods (byMilliseconds, bySeconds, …)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildByMillisecondsShouldTruncateFractionalPart() {
        Duration d = Duration.buildByMilliseconds(1234.567);
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildBySecondsShouldConvertToMilliseconds() {
        Duration d = Duration.buildBySeconds(2.5);
        assertEquals(2500L, d.getMilliseconds()); // 2.5 * 1000
    }

    @Test
    public void buildByMinutesShouldConvertToMilliseconds() {
        Duration d = Duration.buildByMinutes(1.2);
        // 1.2 * 60 * 1000 = 72000
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void buildByHoursShouldConvertToMilliseconds() {
        Duration d = Duration.buildByHours(0.5);
        // 0.5 * 60 * 60 * 1000 = 1_800_000
        assertEquals(1_800_000L, d.getMilliseconds());
    }

    @Test
    public void buildByDaysShouldConvertToMilliseconds() {
        Duration d = Duration.buildByDays(1);
        // 24 * 60 * 60 * 1000 = 86_400_000
        assertEquals(86_400_000L, d.getMilliseconds());
    }

    @Test
    public void buildUnboundedShouldReturnMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for valueOf(String) – normal cases                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void valueOfShouldParseMillisecondsWhenNoUnitIsGiven() {
        Duration d = Duration.valueOf("1234");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseMilliSecondUnit() {
        Duration d = Duration.valueOf("2 milli");
        assertEquals(2L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseMillisecondPlural() {
        Duration d = Duration.valueOf("5 milliseconds");
        assertEquals(5L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseSecondUnitCaseInsensitive() {
        Duration d = Duration.valueOf("3 SeCoNdS");
        assertEquals(3000L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseSecondAlternativeSpelling() {
        Duration d = Duration.valueOf("4 seconde");
        assertEquals(4000L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseMinuteUnit() {
        Duration d = Duration.valueOf("2 minute");
        assertEquals(2L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseHourUnit() {
        Duration d = Duration.valueOf("1 hour");
        assertEquals(Duration.HOURS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseDayUnit() {
        Duration d = Duration.valueOf("0.5 day");
        assertEquals((long) (0.5 * Duration.DAYS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void valueOfShouldAllowWhitespaceBetweenNumberAndUnit() {
        Duration d = Duration.valueOf("  7   minutes  ".trim()); // trim to keep matcher happy
        assertEquals(7L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for valueOf(String) – edge cases & error handling                */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldThrowWhenStringIsEmpty() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldThrowWhenStringHasNoNumericPart() {
        Duration.valueOf("seconds");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldThrowWhenUnitIsUnknown() {
        Duration.valueOf("10 lightyears");
    }

    @Test(expected = NullPointerException.class)
    public void valueOfShouldThrowNPEWhenArgumentIsNull() {
        Duration.valueOf(null);
    }

    @Test
    public void valueOfShouldParseFractionalNumber() {
        Duration d = Duration.valueOf("2.75 seconds");
        assertEquals((long) (2.75 * Duration.SECONDS_COEFFICIENT), d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toString() – representation based on stored milliseconds    */
    /* --------------------------------------------------------------------- */

    @Test
    public void toStringShouldUseMillisecondsWhenBelowOneSecond() {
        Duration d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void toStringShouldUseSecondsWhenBetweenOneSecondAndOneMinute() {
        Duration d = new Duration(5_000);
        assertEquals("5 seconds", d.toString());
    }

    @Test
    public void toStringShouldUseMinutesWhenBetweenOneMinuteAndOneHour() {
        Duration d = new Duration(3 * Duration.MINUTES_COEFFICIENT);
        assertEquals("3 minutes", d.toString());
    }

    @Test
    public void toStringShouldUseHoursWhenOneHourOrMore() {
        Duration d = new Duration(2 * Duration.HOURS_COEFFICIENT);
        assertEquals("2 hours", d.toString());
    }

    @Test
    public void toStringShouldRoundDownWhenNotExactMultiple() {
        Duration d = new Duration(1_500); // 1.5 seconds -> integer division yields 1 second
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void toStringShouldHandleMaximumLongValue() {
        Duration d = Duration.buildUnbounded();
        // Since Long.MAX_VALUE > HOURS_COEFFICIENT, it will be expressed in hours
        long expectedHours = Long.MAX_VALUE / Duration.HOURS_COEFFICIENT;
        assertEquals(expectedHours + " hours", d.toString());
    }
}
