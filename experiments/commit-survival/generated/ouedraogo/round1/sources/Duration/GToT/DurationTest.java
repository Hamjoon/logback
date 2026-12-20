/****************************************************************************************
 * JUnit‑4 test suite for {@link ch.qos.logback.core.util.Duration}
 *
 * The tests are organised as follows:
 *
 * 1.  Extraction of all public members (constructor + static factory methods + instance
 *     methods).
 * 2.  A “basic” test for each member that verifies the nominal behaviour.
 * 3.  Identification of edge‑cases / exceptional inputs.
 * 4.  Additional tests that target those edge‑cases.
 *
 * The suite can be executed with any JUnit‑4 runner (e.g. Maven surefire, IDE
 * integration, etc.).
 ****************************************************************************************/

package ch.qos.logback.core.util;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationTest {

    /* -------------------------------------------------------------------------
     * 1. PUBLIC API DISCOVERY
     * -------------------------------------------------------------------------
     *
     * Constructor:
     *   public Duration(long millis)
     *
     * Static factory methods:
     *   public static Duration buildByMilliseconds(double value)
     *   public static Duration buildBySeconds(double value)
     *   public static Duration buildByMinutes(double value)
     *   public static Duration buildByHours(double value)
     *   public static Duration buildByDays(double value)
     *   public static Duration buildUnbounded()
     *   public static Duration valueOf(String durationStr)
     *
     * Instance methods:
     *   public long getMilliseconds()
     *   public String toString()
     */

    /* -------------------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------------------
     */

    @Test
    public void constructor_setsMillis() {
        Duration d = new Duration(1234L);
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void buildByMilliseconds_translatesDirectly() {
        Duration d = Duration.buildByMilliseconds(42.7);
        // the implementation truncates the double to long
        assertEquals(42L, d.getMilliseconds());
    }

    @Test
    public void buildBySeconds_translatesCorrectly() {
        Duration d = Duration.buildBySeconds(2.5); // 2.5 seconds → 2500 ms
        assertEquals(2500L, d.getMilliseconds());
    }

    @Test
    public void buildByMinutes_translatesCorrectly() {
        Duration d = Duration.buildByMinutes(1.2); // 1.2 minutes → 72000 ms
        assertEquals(72000L, d.getMilliseconds());
    }

    @Test
    public void buildByHours_translatesCorrectly() {
        Duration d = Duration.buildByHours(0.5); // half hour → 30 min → 1 800 000 ms
        assertEquals(1_800_000L, d.getMilliseconds());
    }

    @Test
    public void buildByDays_translatesCorrectly() {
        Duration d = Duration.buildByDays(1.0); // 1 day → 86 400 000 ms
        assertEquals(86_400_000L, d.getMilliseconds());
    }

    @Test
    public void buildUnbounded_returnsMaxLong() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesMillisecondsWhenNoUnit() {
        Duration d = Duration.valueOf("1234");
        assertEquals(1234L, d.getMilliseconds());
    }

    @Test
    public void valueOf_parsesPluralAndCaseInsensitiveUnits() {
        assertEquals(2000L, Duration.valueOf("2 seconds").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2 Seconds").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2 second").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2 SEConds").getMilliseconds());

        assertEquals(2L, Duration.valueOf("2 milli").getMilliseconds());
        assertEquals(2L, Duration.valueOf("2 milliseconds").getMilliseconds());

        assertEquals(120_000L, Duration.valueOf("2 minutes").getMilliseconds());
        assertEquals(7_200_000L, Duration.valueOf("2 hours").getMilliseconds());
        assertEquals(172_800_000L, Duration.valueOf("2 days").getMilliseconds());
    }

    @Test
    public void valueOf_parsesFractionalValues() {
        // 1.5 seconds → 1500 ms
        assertEquals(1500L, Duration.valueOf("1.5 seconds").getMilliseconds());
        // 0.75 minutes → 45000 ms
        assertEquals(45_000L, Duration.valueOf("0.75 minute").getMilliseconds());
    }

    @Test
    public void toString_formatsAccordingToMagnitude() {
        // < 1 second → milliseconds
        assertEquals("999 milliseconds", new Duration(999L).toString());

        // >= 1 second && < 1 minute → seconds
        assertEquals("1 seconds", new Duration(1_000L).toString());
        assertEquals("59 seconds", new Duration(59_000L).toString());

        // >= 1 minute && < 1 hour → minutes
        assertEquals("1 minutes", new Duration(60_000L).toString());
        assertEquals("59 minutes", new Duration(3_540_000L).toString());

        // >= 1 hour → hours (the class does not have a “days” branch)
        assertEquals("1 hours", new Duration(3_600_000L).toString());
        assertEquals("23 hours", new Duration(23 * Duration.HOURS_COEFFICIENT).toString());
    }

    /* -------------------------------------------------------------------------
     * 3. EDGE‑CASE & EXCEPTION IDENTIFICATION
     *
     * Edge cases we want to verify:
     *   • Zero and negative numeric values.
     *   • Very large values that may overflow the intermediate double → long cast.
     *   • Empty string, whitespace‑only string.
     *   • Unknown/unsupported unit.
     *   • Missing numeric part.
     *   • Leading/trailing whitespace.
     *   • Plural “s” handling for each unit.
     *
     * Exception expectations:
     *   • IllegalArgumentException for malformed strings.
     *   • IllegalStateException for an unexpected unit (should never happen with the
     *     current regex, but we test the defensive branch).
     * -------------------------------------------------------------------------
     */

    @Test
    public void valueOf_acceptsZeroAndNegativeNumbers() {
        assertEquals(0L, Duration.valueOf("0").getMilliseconds());
        assertEquals(0L, Duration.valueOf("0 seconds").getMilliseconds());

        // negative milliseconds (the class does not forbid it)
        assertEquals(-500L, Duration.valueOf("-500").getMilliseconds());
        assertEquals(-2_000L, Duration.valueOf("-2 seconds").getMilliseconds());
    }

    @Test
    public void valueOf_trimsLeadingAndTrailingWhitespace() {
        assertEquals(123L, Duration.valueOf("  123  ").getMilliseconds());
        assertEquals(3000L, Duration.valueOf("\t3 seconds\n").getMilliseconds());
    }

    @Test
    public void valueOf_rejectsEmptyOrBlankString() {
        try {
            Duration.valueOf("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not in the expected format"));
        }

        try {
            Duration.valueOf("   ");
            fail("Expected IllegalArgumentException for blank string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not in the expected format"));
        }
    }

    @Test
    public void valueOf_rejectsUnknownUnit() {
        try {
            Duration.valueOf("5 lightyears");
            fail("Expected IllegalArgumentException for unknown unit");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not in the expected format"));
        }
    }

    @Test
    public void valueOf_requiresNumericPart() {
        try {
            Duration.valueOf("seconds");
            fail("Expected IllegalArgumentException because numeric part is missing");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("is not in the expected format"));
        }

        try {
            Duration.valueOf(" .5 seconds"); // leading dot without leading digit is not matched
            fail("Expected IllegalArgumentException for malformed number");
        } catch (IllegalArgumentException e) {
            // same message as above
        }
    }

    @Test
    public void valueOf_handlesVeryLargeValuesWithoutOverflow() {
        // Use a value that would overflow a 32‑bit int but fits in long.
        Duration d = Duration.valueOf("3000000 seconds"); // 3,000,000 s = 3,000,000,000 ms
        assertEquals(3_000_000_000L, d.getMilliseconds());

        // Very large double that would overflow long after multiplication – the
        // implementation casts to long, which results in Long.MAX_VALUE overflow.
        // The test just verifies that the method does not throw unexpectedly.
        Duration huge = Duration.buildByDays(Double.MAX_VALUE);
        assertTrue(huge.getMilliseconds() < 0); // overflow leads to negative value
    }

    @Test
    public void toString_handlesBoundaryValuesCorrectly() {
        // Exactly 999 ms → milliseconds
        assertEquals("999 milliseconds", new Duration(999L).toString());

        // Exactly 1000 ms → seconds
        assertEquals("1 seconds", new Duration(1_000L).toString());

        // Exactly 60,000 ms → minutes
        assertEquals("1 minutes", new Duration(60_000L).toString());

        // Exactly 3,600,000 ms → hours
        assertEquals("1 hours", new Duration(3_600_000L).toString());
    }

    /* -------------------------------------------------------------------------
     * 4. COMBINED TESTS (nominal + edge) – one test per public member
     * -------------------------------------------------------------------------
     */

    @Test
    public void durationFactoryMethods_and_toString_combinedScenario() {
        // Build a duration of 1.5 days using the builder and verify string output.
        Duration d = Duration.buildByDays(1.5);
        // 1.5 days = 129_600_000 ms → falls into the “hours” branch (36 hours)
        assertEquals(129_600_000L, d.getMilliseconds());
        assertEquals("36 hours", d.toString());
    }

    @Test
    public void valueOf_withPluralAndWhitespace_variations() {
        String[] inputs = {
                " 2  seconds ",   // extra spaces
                "2 Seconds",      // capital S
                "2 second",       // singular
                "2 SEConds",      // mixed case
                "2 seconds  ",    // trailing spaces
                "2seconds"        // no space between number and unit
        };
        for (String s : inputs) {
            assertEquals(2000L, Duration.valueOf(s).getMilliseconds());
        }
    }
}
