package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests the {@code toRegex()} method of {@link DatePatternToRegexUtil}.
 * The test verifies that a typical date pattern is converted into a regular
 * expression that matches valid dates and rejects obviously invalid ones.
 */
public class DatePatternToRegexUtil_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: a common ISO‑like date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // Act: obtain the generated regular expression
        String regex = util.toRegex();

        // Assert: the result must be non‑null and non‑empty
        assertNotNull("Generated regex must not be null", regex);
        assertFalse("Generated regex must not be empty", regex.isEmpty());

        // Compile the regex and verify it matches a valid date
        Pattern pattern = Pattern.compile(regex);
        assertTrue("Regex should match a valid date", pattern.matcher("2023-12-31").matches());

        // Verify that it does NOT match an obviously invalid date (wrong month/day length)
        assertFalse("Regex should reject an invalid month", pattern.matcher("2023-13-01").matches());
        assertFalse("Regex should reject an invalid day", pattern.matcher("2023-02-30").matches());

        // Additionally, check that the regex contains the expected digit quantifiers
        // (this is a lightweight sanity check on the conversion logic)
        assertTrue("Regex should contain a 4‑digit year token", regex.contains("\\d{4}"));
        assertTrue("Regex should contain a 2‑digit month token", regex.contains("\\d{2}"));
        assertTrue("Regex should contain a 2‑digit day token", regex.contains("\\d{2}"));
    }
}
