package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    /* ---------- basic constructor & getter ---------- */
    @Test
    public void testConstructorAndGetMilliseconds() {
        Duration d = new Duration(1234L);
        assertEquals(1234L, d.getMilliseconds());
    }

    /* ---------- factory methods (fractional handling) ---------- */
    @Test
    public void testBuildByMillisecondsFractional() {
        Duration d = Duration.buildByMilliseconds(1234.987);
        assertEquals(1234L, d.getMilliseconds()); // truncation
    }

    @Test
    public void testBuildBySecondsFractional() {
        Duration d = Duration.buildBySeconds(1.5); // 1.5 sec = 1500 ms
        assertEquals(1500L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMinutesFractional() {
        Duration d = Duration.buildByMinutes(2.25); // 2.25 min = 135000 ms
        assertEquals(135000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByHoursFractional() {
        Duration d = Duration.buildByHours(0.75); // 0.75 h = 2700000 ms
        assertEquals(2700000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByDaysFractional() {
        Duration d = Duration.buildByDays(1.2); // 1.2 d = 103680000 ms
        assertEquals(103680000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* ---------- valueOf parsing ---------- */
    @Test
    public void testValueOfMillisecondsNoUnit() {
        Duration d = Duration.valueOf("1234");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsWithUnit() {
        Duration d = Duration.valueOf("1234 milli");
        assertEquals(1234L, d.getMilliseconds());

        d = Duration.valueOf("1234 milliseconds");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void testValueOfSecondsSingularAndPlural() {
        Duration d = Duration.valueOf("2 second");
        assertEquals(2000L, d.getMilliseconds());

        d = Duration.valueOf("2 seconds");
        assertEquals(2000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfSecondsAlternativeSpelling() {
        Duration d = Duration.valueOf("2 seconde");
        assertEquals(2000L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMinutes() {
        Duration d = Duration.valueOf("3 minute");
        assertEquals(3 * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());

        d = Duration.valueOf("3 minutes");
        assertEquals(3 * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOfHours() {
        Duration d = Duration.valueOf("4 hour");
        assertEquals(4 * Duration.HOURS_COEFFICIENT, d.getMilliseconds());

        d = Duration.valueOf("4 hours");
        assertEquals(4 * Duration.HOURS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOfDays() {
        Duration d = Duration.valueOf("5 day");
        assertEquals(5 * Duration.DAYS_COEFFICIENT, d.getMilliseconds());

        d = Duration.valueOf("5 days");
        assertEquals(5 * Duration.DAYS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void testValueOfCaseInsensitiveAndWhitespace() {
        Duration d = Duration.valueOf("  7   SeCoNdS  ");
        assertEquals(7000L, d.getMilliseconds());

        d = Duration.valueOf("\t2.5   HoUrS\n");
        assertEquals((long)(2.5 * Duration.HOURS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void testValueOfNegativeNumber() {
        Duration d = Duration.valueOf("-10 seconds");
        assertEquals(-10000L, d.getMilliseconds());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidFormatThrows() {
        Duration.valueOf("not-a-duration");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyStringThrows() {
        Duration.valueOf("");
    }

    @Test(expected = NullPointerException.class)
    public void testValueOfNullThrows() {
        Duration.valueOf(null);
    }

    /* ---------- toString boundary tests ---------- */
    @Test
    public void testToStringMilliseconds() {
        Duration d = new Duration(999L);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToStringExactSecond() {
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringSeconds() {
        Duration d = new Duration(4500L); // 4.5 seconds -> integer division => 4 seconds
        assertEquals("4 seconds", d.toString());
    }

    @Test
    public void testToStringExactMinute() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringMinutes() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT + 30_000L); // 1 minute + 30 sec => 1 minute
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringExactHour() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void testToStringHours() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT + Duration.MINUTES_COEFFICIENT);
        // still less than 2 hours, integer division yields 1 hour
        assertEquals("1 hours", d.toString());
    }

    /* ---------- additional edge cases ---------- */
    @Test
    public void testZeroDurationToString() {
        Duration d = new Duration(0L);
        assertEquals("0 milliseconds", d.toString());
    }

    @Test
    public void testNegativeDurationToString() {
        Duration d = new Duration(-1500L);
        // Negative values follow the same branching logic
        assertEquals("-1 seconds", d.toString());
    }
}
