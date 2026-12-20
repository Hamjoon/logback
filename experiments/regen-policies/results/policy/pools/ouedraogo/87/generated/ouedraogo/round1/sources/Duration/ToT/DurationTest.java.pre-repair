package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // ----------------------------------------------------------------------
    // Constructor & getMilliseconds
    // ----------------------------------------------------------------------
    @Test
    public void constructor_shouldStoreGivenMillis() {
        long value = 12345L;
        Duration d = new Duration(value);
        assertEquals(value, d.getMilliseconds());
    }

    @Test
    public void constructor_shouldAcceptNegativeValues() {
        long value = -500L;
        Duration d = new Duration(value);
        assertEquals(value, d.getMilliseconds());
    }

    // ----------------------------------------------------------------------
    // buildBy* factory methods
    // ----------------------------------------------------------------------
    @Test
    public void buildByMilliseconds_shouldCreateExactMillis() {
        Duration d = Duration.buildByMilliseconds(9876.0);
        assertEquals(9876L, d.getMilliseconds());
    }

    @Test
    public void buildBySeconds_shouldConvertToMillis() {
        Duration d = Duration.buildBySeconds(2.5);
        assertEquals((long) (2.5 * Duration.SECONDS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByMinutes_shouldConvertToMillis() {
        Duration d = Duration.buildByMinutes(1.2);
        assertEquals((long) (1.2 * Duration.MINUTES_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByHours_shouldConvertToMillis() {
        Duration d = Duration.buildByHours(0.75);
        assertEquals((long) (0.75 * Duration.HOURS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void buildByDays_shouldConvertToMillis() {
        Duration d = Duration.buildByDays(3);
        assertEquals(3L * Duration.DAYS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void buildUnbounded_shouldReturnMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    // ----------------------------------------------------------------------
    // valueOf parsing – happy path
    // ----------------------------------------------------------------------
    @Test
    public void valueOf_shouldParseMillisecondsWhenNoUnit() {
        Duration d = Duration.valueOf("  4567   ");
        assertEquals(4567L, d.getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseMilliAndMillisecondUnits() {
        assertEquals(123L, Duration.valueOf("123 milli").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 millisecond").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 milliseconds").getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseSecondsAndPluralAndCaseInsensitive() {
        Duration d = Duration.valueOf("2.5 SeCoNdS");
        assertEquals((long) (2.5 * Duration.SECONDS_COEFFICIENT), d.getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseSecondeAlias() {
        Duration d = Duration.valueOf("1 seconde");
        assertEquals(Duration.SECONDS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseMinutes() {
        Duration d = Duration.valueOf("3 minute");
        assertEquals(3L * Duration.MINUTES_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseHoursPlural() {
        Duration d = Duration.valueOf("4 hours");
        assertEquals(4L * Duration.HOURS_COEFFICIENT, d.getMilliseconds());
    }

    @Test
    public void valueOf_shouldParseDaysAndIgnoreTrailingSpaces() {
        Duration d = Duration.valueOf("   5   days   ");
        assertEquals(5L * Duration.DAYS_COEFFICIENT, d.getMilliseconds());
    }

    // ----------------------------------------------------------------------
    // valueOf parsing – edge cases & errors
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectEmptyString() {
        Duration.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectUnknownUnit() {
        Duration.valueOf("10 lightyears");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectNonNumericPrefix() {
        Duration.valueOf("ten seconds");
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_shouldThrowNPEWhenNull() {
        Duration.valueOf(null);
    }

    @Test
    public void valueOf_shouldHandleZeroAndNegativeNumbers() {
        assertEquals(0L, Duration.valueOf("0 seconds").getMilliseconds());
        assertEquals(-2000L, Duration.valueOf("-2 seconds").getMilliseconds());
    }

    // ----------------------------------------------------------------------
    // toString – boundary conditions
    // ----------------------------------------------------------------------
    @Test
    public void toString_shouldReportMillisecondsBelowOneSecond() {
        Duration d = new Duration(999);
        assertThat(d.toString(), is("999 milliseconds"));
    }

    @Test
    public void toString_shouldReportSecondsBetweenOneAndOneMinute() {
        Duration d = new Duration(Duration.SECONDS_COEFFICIENT * 45);
        assertThat(d.toString(), is("45 seconds"));
    }

    @Test
    public void toString_shouldReportMinutesBetweenOneAndOneHour() {
        Duration d = new Duration(Duration.MINUTES_COEFFICIENT * 12);
        assertThat(d.toString(), is("12 minutes"));
    }

    @Test
    public void toString_shouldReportHoursWhenAtLeastOneHour() {
        Duration d = new Duration(Duration.HOURS_COEFFICIENT * 3 + Duration.MINUTES_COEFFICIENT * 15);
        // integer division drops the minute part, as per implementation
        assertThat(d.toString(), is("3 hours"));
    }

    @Test
    public void toString_shouldHandleExactBoundaryValues() {
        // Exactly one second
        Duration oneSec = new Duration(Duration.SECONDS_COEFFICIENT);
        assertThat(oneSec.toString(), is("1 seconds"));

        // Exactly one minute
        Duration oneMin = new Duration(Duration.MINUTES_COEFFICIENT);
        assertThat(oneMin.toString(), is("1 minutes"));

        // Exactly one hour
        Duration oneHour = new Duration(Duration.HOURS_COEFFICIENT);
        assertThat(oneHour.toString(), is("1 hours"));
    }

    // ----------------------------------------------------------------------
    // Consistency between valueOf and toString
    // ----------------------------------------------------------------------
    @Test
    public void roundTrip_valueOf_then_toString_shouldYieldEquivalentRepresentation() {
        String[] inputs = {
                "123", "123 milli", "123 milliseconds",
                "4.2 seconds", "7 minute", "2 hours", "1 day"
        };
        for (String s : inputs) {
            Duration d = Duration.valueOf(s);
            // Parse the string produced by toString back again and compare millis
            Duration reparsed = Duration.valueOf(d.toString().replaceAll(" milliseconds$", " milli")
                                                             .replaceAll(" seconds$", " second")
                                                             .replaceAll(" minutes$", " minute")
                                                             .replaceAll(" hours$", " hour"));
            assertEquals("Round‑trip failed for: " + s, d.getMilliseconds(), reparsed.getMilliseconds());
        }
    }
}
