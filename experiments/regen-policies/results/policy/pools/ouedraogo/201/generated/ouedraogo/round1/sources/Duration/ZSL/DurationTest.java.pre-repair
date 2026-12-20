package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    // ------------------------------------------------------------------------
    // Factory methods (buildBy...)
    // ------------------------------------------------------------------------

    @Test
    public void testBuildByMillisecondsTruncatesFraction() {
        Duration d = Duration.buildByMilliseconds(123.99);
        assertEquals(123L, d.getMilliseconds());
    }

    @Test
    public void testBuildBySecondsConversion() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds = 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void testBuildByMinutesConversion() {
        Duration d = Duration.buildByMinutes(1.5); // 1.5 minutes = 90,000 ms
        assertEquals(90_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByHoursConversion() {
        Duration d = Duration.buildByHours(0.1); // 0.1 hour = 6 minutes = 360,000 ms
        assertEquals(360_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildByDaysConversion() {
        Duration d = Duration.buildByDays(0.5); // half a day = 12 hours = 43,200,000 ms
        assertEquals(43_200_000L, d.getMilliseconds());
    }

    @Test
    public void testBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    // ------------------------------------------------------------------------
    // valueOf parsing
    // ------------------------------------------------------------------------

    @Test
    public void testValueOfPlainNumberAssumesMilliseconds() {
        Duration d = Duration.valueOf("123");
        assertEquals(123L, d.getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsWithUnitSingularAndPlural() {
        assertEquals(123L, Duration.valueOf("123 milli").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 millisecond").getMilliseconds());
        assertEquals(123L, Duration.valueOf("123 milliseconds").getMilliseconds());
    }

    @Test
    public void testValueOfMillisecondsCaseInsensitive() {
        assertEquals(456L, Duration.valueOf("456 MILLISECOND").getMilliseconds());
        assertEquals(456L, Duration.valueOf("456 MillisecondS").getMilliseconds());
    }

    @Test
    public void testValueOfSeconds() {
        assertEquals(2_000L, Duration.valueOf("2 second").getMilliseconds());
        assertEquals(2_000L, Duration.valueOf("2 seconds").getMilliseconds());
        assertEquals(2_500L, Duration.valueOf("2.5 seconds").getMilliseconds());
    }

    @Test
    public void testValueOfSecondsFrenchSpelling() {
        // The code accepts "seconde" as an alias for "second"
        assertEquals(3_000L, Duration.valueOf("3 seconde").getMilliseconds());
    }

    @Test
    public void testValueOfMinutes() {
        assertEquals(60_000L, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(120_000L, Duration.valueOf("2 minutes").getMilliseconds());
        assertEquals(90_000L, Duration.valueOf("1.5 minute").getMilliseconds());
    }

    @Test
    public void testValueOfHours() {
        assertEquals(3_600_000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(7_200_000L, Duration.valueOf("2 hours").getMilliseconds());
        assertEquals(1_800_000L, Duration.valueOf("0.5 hour").getMilliseconds());
    }

    @Test
    public void testValueOfDays() {
        assertEquals(86_400_000L, Duration.valueOf("1 day").getMilliseconds());
        assertEquals(172_800_000L, Duration.valueOf("2 days").getMilliseconds());
        assertEquals(43_200_000L, Duration.valueOf("0.5 day").getMilliseconds());
    }

    @Test
    public void testValueOfIgnoresAdditionalWhitespaceBetweenNumberAndUnit() {
        assertEquals(5_000L, Duration.valueOf("5    seconds").getMilliseconds());
        assertEquals(5_000L, Duration.valueOf("5\tseconds").getMilliseconds());
    }

    @Test
    public void testValueOfInvalidFormatThrowsIllegalArgumentException() {
        String[] badInputs = {"", "   ", "abc", "10 unknown", "10.5.6 seconds", "seconds 10"};
        for (String input : badInputs) {
            try {
                Duration.valueOf(input);
                fail("Expected IllegalArgumentException for input: [" + input + "]");
            } catch (IllegalArgumentException e) {
                // expected
                assertThat(e.getMessage(), containsString("String value [" + input + "]"));
            }
        }
    }

    // ------------------------------------------------------------------------
    // toString representation
    // ------------------------------------------------------------------------

    @Test
    public void testToStringMillisecondsBelowOneSecond() {
        Duration d = Duration.buildByMilliseconds(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneSecond() {
        Duration d = Duration.buildByMilliseconds(1000);
        assertEquals("1 seconds", d.toString());
    }

    @Test
    public void testToStringSecondsLessThanOneMinute() {
        Duration d = Duration.buildByMilliseconds(15_000); // 15 seconds
        assertEquals("15 seconds", d.toString());
    }

    @Test
    public void testToStringExactlyOneMinute() {
        Duration d = Duration.buildByMilliseconds(60_000);
        assertEquals("1 minutes", d.toString());
    }

    @Test
    public void testToStringMinutesLessThanOneHour() {
        Duration d = Duration.buildByMilliseconds(5 * 60_000); // 5 minutes
        assertEquals("5 minutes", d.toString());
    }

    @Test
    public void testToStringExactlyOneHour() {
        Duration d = Duration.buildByMilliseconds(3_600_000);
        assertEquals("1 hours", d.toString());
    }

    @Test
    public void testToStringHoursGreaterThanOneHour() {
        Duration d = Duration.buildByMilliseconds(3 * 3_600_000); // 3 hours
        assertEquals("3 hours", d.toString());
    }

    @Test
    public void testToStringLargeValueFallsBackToHours() {
        // 2 days in milliseconds should be expressed in hours (48 hours)
        long twoDays = 2L * Duration.DAYS_COEFFICIENT;
        Duration d = new Duration(twoDays);
        assertEquals("48 hours", d.toString());
    }

    @Test
    public void testToStringNegativeValues() {
        Duration d = new Duration(-500);
        assertEquals("-500 milliseconds", d.toString());

        d = new Duration(-2_500);
        assertEquals("-2 seconds", d.toString());

        d = new Duration(-120_000);
        assertEquals("-2 minutes", d.toString());

        d = new Duration(-3_600_000);
        assertEquals("-1 hours", d.toString());
    }

    // ------------------------------------------------------------------------
    // Miscellaneous getters / constructors
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorAndGetter() {
        Duration d = new Duration(42L);
        assertEquals(42L, d.getMilliseconds());
    }
}
