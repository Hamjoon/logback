package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DurationTest {

    /* -------------------------------------------------
     *  Tests for the static factory methods (buildBy*)
     * ------------------------------------------------- */

    @Test
    public void buildByMilliseconds_truncatesFractionalPart() {
        Duration d = Duration.buildByMilliseconds(123.987);
        assertEquals(123L, d.getMilliseconds());
    }

    @Test
    public void buildBySeconds_convertsCorrectly() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds -> 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void buildByMinutes_convertsCorrectly() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes -> 72 000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void buildByHours_convertsCorrectly() {
        Duration d = Duration.buildByHours(0.5); // half an hour -> 30 min -> 1 800 000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void buildByDays_convertsCorrectly() {
        Duration d = Duration.buildByDays(1.0); // 1 day -> 86 400 000 ms
        assertEquals(86400000L, d.getMilliseconds());
    }

    @Test
    public void buildUnbounded_returnsMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* -------------------------------------------------
     *  Tests for valueOf(String)
     * ------------------------------------------------- */

    @Test
    public void valueOf_parsesMillisecondsWhenNoUnitProvided() {
        Duration d = Duration.valueOf("1500");
        assertEquals(1500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesMillisecondsWithUnit() {
        Duration d = Duration.valueOf("2500 milli");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesMillisecondsWithPluralAndSpace() {
        Duration d = Duration.valueOf("  3000  milliseconds  ");
        // The pattern allows optional whitespace between number and unit
        assertEquals(3000L, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesSecondsAndHandlesPlural() {
        Duration d = Duration.valueOf("  2.5 seconds ");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesMinutesCaseInsensitive() {
        Duration d = Duration.valueOf("3 MINUTE");
        assertEquals(3L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesHoursWithTrailingS() {
        Duration d = Duration.valueOf("1.5 hourS");
        assertEquals((long) (1.5 * Duration.HOURS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesDaysSingularAndPlural() {
        Duration d1 = Duration.valueOf("2 day");
        Duration d2 = Duration.valueOf("2 days");
        assertEquals(d1.getMilliseconds(), d2.getMilliseconds());
        assertEquals(2L * Duration.DAYS_COEFFICIENT, d1.getMilliseconds());
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_throwsOnInvalidFormat() {
        Duration.valueOf("not-a-number seconds");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_throwsOnEmptyString() {
        Duration.valueOf("");
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_throwsOnNull() {
        Duration.valueOf(null);
    }

    @Test
    public void valueOf_allowsLeadingAndTrailingWhitespace() {
        Duration d = Duration.valueOf("   7   minutes   ");
        assertEquals(7L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOf_allowsDecimalWithoutLeadingZero() {
        Duration d = Duration.valueOf(".75 hour");
        assertEquals((long) (0.75 * Duration.HOURS_COEFFICIENT), d.getMilliseconds());
    }

    /* -------------------------------------------------
     *  Tests for toString()
     * ------------------------------------------------- */

    @Test
    public void toString_formatsMillisecondsBelowOneSecond() {
        Duration d = Duration.buildByMilliseconds(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void toString_formatsExactOneSecond() {
        Duration d = Duration.buildBySeconds(1);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void toString_formatsSecondsBelowOneMinute() {
        Duration d = Duration.buildBySeconds(45);
        assertEquals("45 seconds", d.toString());
    }

    @Test
    public void toString_formatsExactOneMinute() {
        Duration d = Duration.buildByMinutes(1);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void toString_formatsMinutesBelowOneHour() {
        Duration d = Duration.buildByMinutes(12);
        assertEquals("12 minutes", d.toString());
    }

    @Test
    public void toString_formatsExactOneHour() {
        Duration d = Duration.buildByHours(1);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void toString_formatsHoursAboveOneHour() {
        Duration d = Duration.buildByHours(5);
        assertEquals("5 hours", d.toString());
    }

    @Test
    public void toString_handlesNegativeDurations() {
        Duration d = new Duration(-1500);
        // Negative values fall into the seconds bucket because -1500 < SECONDS_COEFFICIENT (1000) is false,
        // but -1500 < MINUTES_COEFFICIENT is true, so it will be expressed in seconds.
        assertEquals("-1 seconds", d.toString());
    }

    @Test
    public void toString_handlesZeroDuration() {
        Duration d = Duration.buildByMilliseconds(0);
        assertEquals("0 milliseconds", d.toString());
    }

    /* -------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void getMilliseconds_returnsExactValuePassedToConstructor() {
        Duration d = new Duration(123456789L);
        assertEquals(123456789L, d.getMilliseconds());
    }

    @Test
    public void valueOf_roundTripThroughToString_andBack() {
        Duration original = Duration.buildByHours(3.75); // 3.75 h -> 13 500 000 ms
        String textual = original.toString(); // "13 hours" (since > hour bucket, integer division)
        // The textual representation loses the fractional part, so we parse it back and compare milliseconds
        Duration parsed = Duration.valueOf(textual);
        // The parsed value will be 13 hours -> 13 * HOURS_COEFFICIENT
        assertEquals(13L * Duration.HOURS_COEFFICIENT, parsed.getMilliseconds());
        // Ensure the original is greater or equal (because of truncation)
        assertTrue(original.getMilliseconds() >= parsed.getMilliseconds());
    }
}
