package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link Duration}.
 * Covers:
 * <ul>
 *   <li>All static builder methods</li>
 *   <li>{@link Duration#valueOf(String)}</li>
 *   <li>{@link Duration#toString()}</li>
 *   <li>Boundary and error conditions</li>
 * </ul>
 */
public class DurationTest {

    /* -----------------------------------------------------------
     *  Builder methods – basic conversion correctness
     * ----------------------------------------------------------- */

    @Test
    public void buildByMilliseconds_TruncatesDecimalPart() {
        Duration d = Duration.buildByMilliseconds(1234.987);
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildBySeconds_ConvertsToMilliseconds() {
        Duration d = Duration.buildBySeconds(1.5); // 1.5 seconds = 1500 ms
        assertEquals(1500L, d.getMilliseconds());
    }

    @Test
    public void buildByMinutes_ConvertsToMilliseconds() {
        Duration d = Duration.buildByMinutes(2.25); // 2.25 minutes = 135000 ms
        assertEquals(135000L, d.getMilliseconds());
    }

    @Test
    public void buildByHours_ConvertsToMilliseconds() {
        Duration d = Duration.buildByHours(0.5); // half hour = 30 min = 1800000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void buildByDays_ConvertsToMilliseconds() {
        Duration d = Duration.buildByDays(1.0); // 1 day = 24 h = 86400000 ms
        assertEquals(86400000L, d.getMilliseconds());
    }

    @Test
    public void buildUnbounded_ReturnsMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    /* -----------------------------------------------------------
     *  valueOf – parsing various valid strings
     * ----------------------------------------------------------- */

    @Test
    public void valueOf_ParsesMilliseconds_NoUnit() {
        Duration d = Duration.valueOf("2500");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesMilliseconds_WithMilliUnit() {
        Duration d = Duration.valueOf("2500 milli");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesMilliseconds_WithMillisecondPlural() {
        Duration d = Duration.valueOf("2500 milliseconds");
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesSeconds_SingularAndPlural_IgnoringCase() {
        Duration d1 = Duration.valueOf("2 second");
        Duration d2 = Duration.valueOf("2 seconds");
        Duration d3 = Duration.valueOf("2 SeCoNdS");
        assertEquals(2000L, d1.getMilliseconds());
        assertEquals(2000L, d2.getMilliseconds());
        assertEquals(2000L, d3.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesMinutes_WithSpaceAndPlural() {
        Duration d = Duration.valueOf("3.5 minutes");
        // 3.5 * 60 * 1000 = 210000 ms
        assertEquals(210000L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesHours_WithNoSpace() {
        Duration d = Duration.valueOf("4hours");
        // 4 * 60 * 60 * 1000 = 14400000 ms
        assertEquals(14400000L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesDays_WithTrailingS() {
        Duration d = Duration.valueOf("1.2 days");
        // 1.2 * 24 * 60 * 60 * 1000 = 103680000 ms
        assertEquals(103680000L, d.getMilliseconds());
    }

    @Test
    public void valueOf_ParsesWithLeadingAndTrailingSpaces() {
        Duration d = Duration.valueOf("   7   minute   ");
        assertEquals(7 * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_ThrowsOnInvalidFormat() {
        Duration.valueOf("not-a-number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_ThrowsOnUnsupportedUnit() {
        Duration.valueOf("10 weeks"); // "weeks" not defined in pattern
    }

    /* -----------------------------------------------------------
     *  toString – representation based on magnitude
     * ----------------------------------------------------------- */

    @Test
    public void toString_UsesMillisecondsWhenBelowOneSecond() {
        Duration d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void toString_UsesSecondsWhenBetweenOneSecondAndOneMinute() {
        Duration d = new Duration(1500); // 1.5 seconds -> truncated to 1 second in string
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void toString_UsesMinutesWhenBetweenOneMinuteAndOneHour() {
        Duration d = new Duration(3 * Duration.MINUTES_COEFFICIENT + 30_000); // 3 minutes + 30 seconds
        // integer division yields 3 minutes
        assertEquals("3 minutes", d.toString());
    }

    @Test
    public void toString_UsesHoursWhenOneHourOrMore() {
        Duration d = new Duration(2 * Duration.HOURS_COEFFICIENT + 5 * Duration.MINUTES_COEFFICIENT);
        // integer division yields 2 hours
        assertEquals("2 hours", d.toString());
    }

    @Test
    public void toString_EdgeExactlyOneSecond() {
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void toString_EdgeExactlyOneMinute() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void toString_EdgeExactlyOneHour() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
    }

    /* -----------------------------------------------------------
     *  Additional sanity checks
     * ----------------------------------------------------------- */

    @Test
    public void getMilliseconds_ReturnsOriginalValue() {
        long expected = 123456789L;
        Duration d = new Duration(expected);
        assertEquals(expected, d.getMilliseconds());
    }

    @Test
    public void valueOf_HandlesDecimalWithoutLeadingZero() {
        Duration d = Duration.valueOf(".75 hour"); // .75 hour = 45 minutes = 2700000 ms
        assertEquals(2700000L, d.getMilliseconds());
    }

    @Test
    public void valueOf_HandlesZeroValue() {
        Duration d = Duration.valueOf("0 day");
        assertEquals(0L, d.getMilliseconds());
        assertEquals("0 milliseconds", d.toString());
    }

    @Test
    public void valueOf_HandlesNegativeValues() {
        Duration d = Duration.valueOf("-2 seconds");
        assertEquals(-2000L, d.getMilliseconds());
        // toString for negative values follows same magnitude rules
        assertEquals("-2 seconds", d.toString());
    }

    @Test
    public void toString_NegativeValuesFollowSameThresholdLogic() {
        Duration d = new Duration(-1500L);
        assertEquals("-1 seconds", d.toString());
    }

    @Test
    public void valueOf_AllSupportedUnitsCaseInsensitive() {
        String[] inputs = {
                "10 milli", "10 millisecond", "10 milliseconds",
                "10 second", "10 seconds", "10 SeCoNdS",
                "10 minute", "10 minutes",
                "10 hour", "10 hours",
                "10 day", "10 days"
        };
        long[] expectedMillis = {
                10L,
                10L,
                10L,
                10_000L,
                10_000L,
                10_000L,
                10 * Duration.MINUTES_COEFFICIENT,
                10 * Duration.MINUTES_COEFFICIENT,
                10 * Duration.HOURS_COEFFICIENT,
                10 * Duration.HOURS_COEFFICIENT,
                10 * Duration.DAYS_COEFFICIENT,
                10 * Duration.DAYS_COEFFICIENT
        };

        for (int i = 0; i < inputs.length; i++) {
            Duration d = Duration.valueOf(inputs[i]);
            assertEquals("Failed for input: " + inputs[i], expectedMillis[i], d.getMilliseconds());
        }
    }
}
