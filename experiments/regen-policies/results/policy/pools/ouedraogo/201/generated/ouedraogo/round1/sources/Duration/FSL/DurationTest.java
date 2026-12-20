package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    /* --------------------------------------------------------------
     *  Constructor / getMilliseconds
     * -------------------------------------------------------------- */
    @Test
    public void constructorShouldStoreMilliseconds() {
        Duration d = new Duration(12345L);
        assertEquals(12345L, d.getMilliseconds());
    }

    /* --------------------------------------------------------------
     *  buildBy* factory methods – integer and fractional values
     * -------------------------------------------------------------- */
    @Test
    public void buildByMillisecondsHandlesFractionalValues() {
        Duration d = Duration.buildByMilliseconds(1234.9);
        // casting to long truncates the fractional part
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildBySecondsConvertsCorrectly() {
        Duration d = Duration.buildBySeconds(2.5);
        assertEquals((long) (2.5 * Duration.SECONDS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByMinutesConvertsCorrectly() {
        Duration d = Duration.buildByMinutes(1.2);
        assertEquals((long) (1.2 * Duration.MINUTES_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByHoursConvertsCorrectly() {
        Duration d = Duration.buildByHours(0.75);
        assertEquals((long) (0.75 * Duration.HOURS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByDaysConvertsCorrectly() {
        Duration d = Duration.buildByDays(1.0);
        assertEquals(Duration.DAYS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void buildUnboundedReturnsMaxValue() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* --------------------------------------------------------------
     *  valueOf – parsing of supported units (singular, plural, case‑insensitive)
     * -------------------------------------------------------------- */
    @Test
    public void valueOfParsesMillisecondsWhenNoUnitIsGiven() {
        Duration d = Duration.valueOf("987");
        assertEquals(987L, d.getMilliseconds());
    }

    @Test
    public void valueOfParsesMilliAndMillisecondUnits() {
        assertEquals(10L, Duration.valueOf("10 milli").getMilliseconds());
        assertEquals(10L, Duration.valueOf("10 milliseconds").getMilliseconds());
        assertEquals(10L, Duration.valueOf("10 MILLISECOND").getMilliseconds());
    }

    @Test
    public void valueOfParsesSecondUnitsIncludingPluralAndCaseVariations() {
        assertEquals(2000L, Duration.valueOf("2 second").getMilliseconds());
        assertEquals(3000L, Duration.valueOf("3 seconds").getMilliseconds());
        assertEquals(3500L, Duration.valueOf("3.5 SeCoNdS").getMilliseconds());
    }

    @Test
    public void valueOfParsesMinuteUnits() {
        assertEquals(Duration.MINUTES_COEFFICIENT, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(2L * Duration.MINUTES_COEFFICIENT, Duration.valueOf("2 minutes").getMilliseconds());
        assertEquals((long) (1.5 * Duration.MINUTES_COEFFICIENT), Duration.valueOf("1.5 minute").getMilliseconds());
    }

    @Test
    public void valueOfParsesHourUnits() {
        assertEquals(Duration.HOURS_COEFFICIENT, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(3L * Duration.HOURS_COEFFICIENT, Duration.valueOf("3 hours").getMilliseconds());
        assertEquals((long) (0.25 * Duration.HOURS_COEFFICIENT), Duration.valueOf("0.25 hour").getMilliseconds());
    }

    @Test
    public void valueOfParsesDayUnits() {
        assertEquals(Duration.DAYS_COEFFICIENT, Duration.valueOf("1 day").getMilliseconds());
        assertEquals(2L * Duration.DAYS_COEFFICIENT, Duration.valueOf("2 days").getMilliseconds());
        assertEquals((long) (1.75 * Duration.DAYS_COEFFICIENT), Duration.valueOf("1.75 Days").getMilliseconds());
    }

    @Test
    public void valueOfIgnoresWhitespaceAroundNumberAndUnit() {
        Duration d = Duration.valueOf("   5   minutes   ");
        assertEquals(5L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOfRejectsInvalidFormats() {
        // not matching the pattern at all
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("ten seconds"));
        // unknown unit – pattern does not match, also IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("5 weeks"));
        // empty string
        assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(""));
    }

    @Test
    public void valueOfWithNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Duration.valueOf(null));
    }

    /* --------------------------------------------------------------
     *  toString – human readable representation based on magnitude
     * -------------------------------------------------------------- */
    @Test
    public void toStringShowsMillisecondsWhenBelowOneSecond() {
        Duration d = new Duration(999L);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void toStringShowsSecondsWhenBetweenOneSecondAndOneMinute() {
        Duration d = new Duration(1500L); // 1.5 seconds -> truncated to 1 second
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void toStringShowsMinutesWhenBetweenOneMinuteAndOneHour() {
        long millis = 5L * Duration.MINUTES_COEFFICIENT + 30_000L; // 5 minutes 30 seconds
        Duration d = new Duration(millis);
        assertEquals("5 minutes", d.toString());
    }

    @Test
    public void toStringShowsHoursWhenOneHourOrMore() {
        long millis = 2L * Duration.HOURS_COEFFICIENT + 15L * Duration.MINUTES_COEFFICIENT;
        Duration d = new Duration(millis);
        assertEquals("2 hours", d.toString());
    }

    @Test
    public void toStringHandlesExactBoundaryValues() {
        // exactly 1 second
        assertEquals("1 seconds", new Duration(Duration.SECONDS_COEFFICIENT).toString());
        // exactly 1 minute
        assertEquals("1 minutes", new Duration(Duration.MINUTES_COEFFICIENT).toString());
        // exactly 1 hour
        assertEquals("1 hours", new Duration(Duration.HOURS_COEFFICIENT).toString());
    }

    /* --------------------------------------------------------------
     *  Integration style checks – round‑trip via valueOf and toString
     * -------------------------------------------------------------- */
    @Test
    public void roundTripValueOfAndToStringPreservesMagnitude() {
        String[] inputs = {
                "500",               // ms
                "2 seconds",         // seconds
                "3 minutes",         // minutes
                "4 hours",           // hours
                "1.5 days"           // days (will be expressed as hours)
        };
        for (String txt : inputs) {
            Duration d = Duration.valueOf(txt);
            String txt2 = d.toString();
            // Parse the string produced by toString and compare milliseconds
            Duration d2 = Duration.valueOf(txt2);
            assertEquals("Round‑trip failed for: " + txt, d.getMilliseconds(), d2.getMilliseconds());
        }
    }
}
