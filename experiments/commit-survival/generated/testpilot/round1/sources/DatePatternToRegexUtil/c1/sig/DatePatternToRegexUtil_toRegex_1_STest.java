package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DatePatternToRegexUtil#toRegex()}.
 */
public class DatePatternToRegexUtil_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Test a simple ISO date pattern
        DatePatternToRegexUtil isoUtil = new DatePatternToRegexUtil("yyyy-MM-dd");
        String isoRegex = isoUtil.toRegex();
        // Expected regex: four digits, dash, two digits, dash, two digits
        assertEquals("\\d{4}-\\d{2}-\\d{2}", isoRegex);
        assertThat("2023-08-15", Matchers.matchesPattern(isoRegex));

        // Test a time‑stamp pattern with milliseconds
        DatePatternToRegexUtil timeUtil = new DatePatternToRegexUtil("HH:mm:ss.SSS");
        String timeRegex = timeUtil.toRegex();
        // Expected regex: two digits, colon, two digits, colon, two digits, dot, three digits
        assertEquals("\\d{2}:\\d{2}:\\d{2}\\.\\d{3}", timeRegex);
        assertThat("14:35:07.123", Matchers.matchesPattern(timeRegex));

        // Ensure the regex does not accept an invalid string
        assertFalse("14:35:07".matches(timeRegex));
    }
}
