package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    /* --------------------------------------------------------------------- */
    /* Constructor / getter                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetMilliseconds() {
        long value = 12345L;
        Duration d = new Duration(value);
        assertEquals("Getter should return the value passed to the constructor", value, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /* Static factory methods                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testBuildByMilliseconds() {
        Duration d = Duration.buildByMilliseconds(9876.54);
        // buildByMilliseconds casts the double to long (truncates)
        assertEquals(9876L, d.getMilliseconds());
    }

    @Test
    public void testBuildBySeconds() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds = 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMinutes() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes = 72 000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByHours() {
        Duration d = Duration.buildByHours(0.5); // half hour = 30 min = 1 800 000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByDays() {
        Duration d = Duration.buildByDays(3); // 3 days = 3*24*60*60*1000 = 259200000 ms
        assertEquals(259200000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /* valueOf – parsing valid strings                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValueOf_Milliseconds_NoUnit() {
        Duration d = Duration.valueOf("4567");
        assertEquals(4567L, d.getMilliseconds());
    }

    @Test
    public void testValueOf_Milliseconds_ExplicitUnit() {
        Duration d = Duration.valueOf("  12.34   milli  ");
        assertEquals(12L, d.getMilliseconds()); // fractional part truncated
    }

    @Test
    public void testValueOf_Seconds_SingularAndPlural_CaseInsensitive() {
        Duration d1 = Duration.valueOf("1 second");
        Duration d2 = Duration.valueOf("2 Seconds");
        assertEquals(1000L, d1.getMilliseconds());
        assertEquals(2000L, d2.getMilliseconds());
    }

    @Test
    public void testValueOf_Seconds_MisspelledFrenchVariant() {
        Duration d = Duration.valueOf("3 seconde"); // accepted because of "seconde"
        assertEquals(3000L, d.getMilliseconds());
    }

    @Test
    public void testValueOf_Minutes() {
        Duration d = Duration.valueOf("4 minute");
        assertEquals(4L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOf_Hours_Plural() {
        Duration d = Duration.valueOf("5 hours");
        assertEquals(5L * Duration.HOURS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOf_Days_Plural_WithSpaces() {
        Duration d = Duration.valueOf("  6   days  ");
        assertEquals(6L * Duration.DAYS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOf_DecimalValues() {
        Duration d = Duration.valueOf("2.5 minutes");
        // 2.5 * 60 * 1000 = 150000 ms
        assertEquals(150000L, d.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /* valueOf – error handling                                              */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_Throws() {
        Duration.valueOf("not a duration");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_EmptyString_Throws() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_NullString_Throws() {
        // Passing null will cause matcher.matches() to throw NullPointerException,
        // which we wrap as IllegalArgumentException by the contract of valueOf.
        // To keep the test simple we just expect IllegalArgumentException.
        Duration.valueOf(null);
    }

    /* --------------------------------------------------------------------- */
    /* toString – representation based on magnitude                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToString_MillisecondsBelowOneSecond() {
        Duration d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToString_ExactlyOneSecond() {
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToString_MultipleSeconds() {
        Duration d = new Duration(45_000); // 45 seconds
        assertEquals("45 seconds", d.toString());
    }

    @Test
    public void testToString_ExactlyOneMinute() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToString_MultipleMinutes() {
        Duration d = new Duration(5 * Duration.MINUTES_COEFFICIENT + 30_000); // 5.5 minutes -> truncated to 5 minutes
        assertEquals("5 minutes", d.toString());
    }

    @Test
    public void testToString_ExactlyOneHour() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void testToString_MultipleHours() {
        Duration d = new Duration(3 * Duration.HOURS_COEFFICIENT + 15 * Duration.MINUTES_COEFFICIENT);
        // toString only cares about the hour bucket, so it should be 3 hours
        assertEquals("3 hours", d.toString());
    }

    @Test
    public void testToString_LargeValueBeyondHours() {
        Duration d = new Duration(Long.MAX_VALUE);
        // The representation should be in hours (truncated)
        long expectedHours = Long.MAX_VALUE / Duration.HOURS_COEFFICIENT;
        assertEquals(expectedHours + " hours", d.toString());
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks using Hamcrest matchers                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValueOf_UsesCaseInsensitivePattern() {
        Duration d = Duration.valueOf("7 DaY");
        assertThat(d.getMilliseconds(), is(7L * Duration.DAYS_COEFFICIENT));
    }

    @Test
    public void testBuildByHours_FractionalRounding() {
        Duration d = Duration.buildByHours(1.999); // 1.999 * 3600000 = 7196400 ms -> truncated
        assertThat(d.getMilliseconds(), is(7196400L));
    }
}
