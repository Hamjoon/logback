package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link Duration}.
 */
public class DurationTest {

    // -------------------------------------------------------------------------
    // Helper constants mirroring Duration's internal coefficients (for readability)
    // -------------------------------------------------------------------------
    private static final long MILLIS_IN_SECOND = Duration.SECONDS_COEFFICIENT;
    private static final long MILLIS_IN_MINUTE = Duration.MINUTES_COEFFICIENT;
    private static final long MILLIS_IN_HOUR   = Duration.HOURS_COEFFICIENT;
    private static final long MILLIS_IN_DAY    = Duration.DAYS_COEFFICIENT;

    // -------------------------------------------------------------------------
    // Constructor & getMilliseconds()
    // -------------------------------------------------------------------------
    @Test
    public void constructor_ShouldStoreGivenMilliseconds() {
        long expected = 12345L;
        Duration d = new Duration(expected);
        assertEquals("Constructor must store the supplied millis value", expected, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // buildBy*() static factories
    // -------------------------------------------------------------------------
    @Test
    public void buildByMilliseconds_ShouldTruncateFractionalPart() {
        Duration d = Duration.buildByMilliseconds(1234.987);
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildBySeconds_ShouldConvertCorrectly() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds = 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void buildByMinutes_ShouldConvertCorrectly() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes = 72 seconds = 72000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void buildByHours_ShouldConvertCorrectly() {
        Duration d = Duration.buildByHours(0.5); // half an hour = 30 minutes = 1800 seconds = 1_800_000 ms
        assertEquals(1800000L, d.getMilliseconds());
    }

    @Test
    public void buildByDays_ShouldConvertCorrectly() {
        Duration d = Duration.buildByDays(1.0); // 1 day = 24 hours = 86_400_000 ms
        assertEquals(MILLIS_IN_DAY, d.getMilliseconds());
    }

    @Test
    public void buildUnbounded_ShouldReturnMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // valueOf() parsing – positive test cases for each supported unit
    // -------------------------------------------------------------------------
    @Test
    public void valueOf_Milliseconds_NoUnit_AssumesMilliseconds() {
        Duration d = Duration.valueOf("456");
        assertEquals(456L, d.getMilliseconds());
    }

    @Test
    public void valueOf_Milliseconds_WithUnit_SingularAndPlural() {
        assertEquals(123L, Duration.valueOf("123 milli").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 millisecond").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 milliseconds").getMilliseconds());
    }

    @Test
    public void valueOf_Seconds_CaseInsensitiveAndPlural() {
        assertEquals(5 * MILLIS_IN_SECOND, Duration.valueOf("5 second").getMilliseconds());
        assertEquals(5 * MILLIS_IN_SECOND, Duration.valueOf("5 seconds").getMilliseconds());
        assertEquals(5 * MILLIS_IN_SECOND, Duration.valueOf("5 SeCoNdS").getMilliseconds());
    }

    @Test
    public void valueOf_Minutes_SingularAndPlural() {
        assertEquals(2 * MILLIS_IN_MINUTE, Duration.valueOf("2 minute").getMilliseconds());
        assertEquals(2 * MILLIS_IN_MINUTE, Duration.valueOf("2 minutes").getMilliseconds());
    }

    @Test
    public void valueOf_Hours_SingularAndPlural() {
        assertEquals(3 * MILLIS_IN_HOUR, Duration.valueOf("3 hour").getMilliseconds());
        assertEquals(3 * MILLIS_IN_HOUR, Duration.valueOf("3 hours").getMilliseconds());
    }

    @Test
    public void valueOf_Days_SingularAndPlural() {
        assertEquals(4 * MILLIS_IN_DAY, Duration.valueOf("4 day").getMilliseconds());
        assertEquals(4 * MILLIS_IN_DAY, Duration.valueOf("4 days").getMilliseconds());
    }

    @Test
    public void valueOf_FractionalValues_ShouldBeHandled() {
        Duration d = Duration.valueOf("1.5 seconds");
        assertEquals((long) (1.5 * MILLIS_IN_SECOND), d.getMilliseconds());

        d = Duration.valueOf("0.75 minute");
        assertEquals((long) (0.75 * MILLIS_IN_MINUTE), d.getMilliseconds());
    }

    @Test
    public void valueOf_WhitespaceVariations_ShouldBeIgnored() {
        Duration d = Duration.valueOf("  7   hours  ");
        assertEquals(7 * MILLIS_IN_HOUR, d.getMilliseconds());

        d = Duration.valueOf("\t12\tseconds\n");
        assertEquals(12 * MILLIS_IN_SECOND, d.getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // valueOf() – negative test cases (invalid inputs)
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void valueOf_InvalidFormat_ShouldThrow() {
        Duration.valueOf("not-a-number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_UnsupportedUnit_ShouldThrow() {
        Duration.valueOf("10 weeks");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_EmptyString_ShouldThrow() {
        Duration.valueOf("");
    }

    // -------------------------------------------------------------------------
    // toString() – behavior across magnitude thresholds
    // -------------------------------------------------------------------------
    @Test
    public void toString_MillisLessThanOneSecond() {
        Duration d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void toString_ExactlyOneSecond() {
        Duration d = new Duration(MILLIS_IN_SECOND);
        assertEquals("1 seconds", d.toString()); // note: the implementation uses "seconds" plural even for 1
    }

    @Test
    public void toString_MillisBetweenSecondAndMinute() {
        Duration d = new Duration(45 * MILLIS_IN_SECOND + 123); // 45 seconds + extra ms, should truncate
        assertEquals("45 seconds", d.toString());
    }

    @Test
    public void toString_ExactlyOneMinute() {
        Duration d = new Duration(MILLIS_IN_MINUTE);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void toString_MillisBetweenMinuteAndHour() {
        Duration d = new Duration(12 * MILLIS_IN_MINUTE + 999);
        assertEquals("12 minutes", d.toString());
    }

    @Test
    public void toString_ExactlyOneHour() {
        Duration d = new Duration(MILLIS_IN_HOUR);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void toString_MillisGreaterThanHour() {
        Duration d = new Duration(3 * MILLIS_IN_HOUR + 30 * MILLIS_IN_MINUTE);
        assertEquals("3 hours", d.toString()); // fraction is dropped
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -------------------------------------------------------------------------
    @Test
    public void valueOf_MixedCaseAndPlural_ShouldParseCorrectly() {
        Duration d = Duration.valueOf("2 DaYs");
        assertThat(d.getMilliseconds(), Matchers.is(2L * MILLIS_IN_DAY));
    }

    @Test
    public void buildBySeconds_NegativeValue_ShouldPreserveSign() {
        Duration d = Duration.buildBySeconds(-3);
        assertEquals(-3 * MILLIS_IN_SECOND, d.getMilliseconds());
    }

    @Test
    public void toString_NegativeDuration_ShouldFollowSameRules() {
        Duration d = new Duration(-1500); // -1.5 seconds => magnitude < minute, > second
        assertEquals("-1 seconds", d.toString()); // integer division truncates toward zero
    }
}
