package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // -------------------------------------------------------------------------
    // Constructor / getter
    // -------------------------------------------------------------------------
    @Test
    public void constructorShouldStoreMilliseconds() {
        Duration d = new Duration(1234L);
        assertEquals(1234L, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // buildBy* factory methods – basic conversion & truncation
    // -------------------------------------------------------------------------
    @Test
    public void buildByMillisecondsShouldTruncateFractionalPart() {
        Duration d = Duration.buildByMilliseconds(1234.987);
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildBySecondsShouldConvertCorrectly() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds -> 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void buildByMinutesShouldConvertCorrectly() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes -> 72000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void buildByHoursShouldConvertCorrectly() {
        Duration d = Duration.buildByHours(0.5); // half hour -> 30 min -> 1800000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void buildByDaysShouldConvertCorrectly() {
        Duration d = Duration.buildByDays(1.0); // 1 day -> 86400000 ms
        assertEquals(86400000L, d.getMilliseconds());
    }

    @Test
    public void buildUnboundedShouldReturnMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // valueOf – parsing various valid strings
    // -------------------------------------------------------------------------
    @Test
    public void valueOfShouldParseMillisecondsWhenNoUnitIsGiven() {
        Duration d = Duration.valueOf("  42  ");
        assertEquals(42L, d.getMilliseconds());
    }

    @Test
    public void valueOfShouldParseExplicitMillisecondUnit() {
        assertEquals(123L, Duration.valueOf("123 milli").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 milliseconds").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 MILLISECONDs").getMilliseconds());
    }

    @Test
    public void valueOfShouldParseSecondsSingularAndPlural() {
        assertEquals(2000L, Duration.valueOf("2 second").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2 seconds").getMilliseconds());
        assertEquals(2500L, Duration.valueOf("2.5 seconds").getMilliseconds());
    }

    @Test
    public void valueOfShouldParseMinute() {
        assertEquals(60000L, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(90000L, Duration.valueOf("1.5 minutes").getMilliseconds());
    }

    @Test
    public void valueOfShouldParseHour() {
        assertEquals(3600000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(5400000L, Duration.valueOf("1.5 hours").getMilliseconds());
    }

    @Test
    public void valueOfShouldParseDay() {
        assertEquals(86400000L, Duration.valueOf("1 day").getMilliseconds());
        assertEquals(129600000L, Duration.valueOf("1.5 days").getMilliseconds());
    }

    @Test
    public void valueOfShouldIgnoreCaseAndExtraSpaces() {
        Duration d = Duration.valueOf("\t  3.5   SeCoNdS  ");
        assertEquals(3500L, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // valueOf – invalid inputs
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectNonMatchingString() {
        Duration.valueOf("ten seconds");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectEmptyString() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectNull() {
        Duration.valueOf(null);
    }

    // -------------------------------------------------------------------------
    // toString – representation based on magnitude
    // -------------------------------------------------------------------------
    @Test
    public void toStringShouldUseMillisecondsWhenBelowOneSecond() {
        Duration d = new Duration(999);
        assertThat(d.toString(), is("999 milliseconds"));
    }

    @Test
    public void toStringShouldUseSecondsWhenBelowOneMinute() {
        Duration d = new Duration(1500); // 1.5 seconds -> 1 second displayed
        assertThat(d.toString(), is("1 seconds"));
    }

    @Test
    public void toStringShouldUseMinutesWhenBelowOneHour() {
        Duration d = new Duration(2 * Duration.MINUTES_COEFFICIENT + 30_000); // 2.5 minutes
        assertThat(d.toString(), is("2 minutes"));
    }

    @Test
    public void toStringShouldUseHoursWhenEqualOrAboveOneHour() {
        Duration d = new Duration(3 * Duration.HOURS_COEFFICIENT + 45 * Duration.MINUTES_COEFFICIENT);
        assertThat(d.toString(), is("3 hours"));
    }

    @Test
    public void toStringZeroDuration() {
        Duration d = new Duration(0);
        assertThat(d.toString(), is("0 milliseconds"));
    }

    // -------------------------------------------------------------------------
    // Consistency between valueOf and build* methods
    // -------------------------------------------------------------------------
    @Test
    public void valueOfAndBuildMethodsShouldYieldEqualDurations() {
        assertEquals(Duration.buildBySeconds(5).getMilliseconds(),
                     Duration.valueOf("5 seconds").getMilliseconds());

        assertEquals(Duration.buildByMinutes(2).getMilliseconds(),
                     Duration.valueOf("2 minutes").getMilliseconds());

        assertEquals(Duration.buildByHours(1).getMilliseconds(),
                     Duration.valueOf("1 hour").getMilliseconds());

        assertEquals(Duration.buildByDays(0.75).getMilliseconds(),
                     Duration.valueOf("0.75 days").getMilliseconds());
    }
}
