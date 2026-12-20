package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests the {@code toRegex()} method of {@link DatePatternToRegexUtil}.
 * The test verifies that a typical date pattern is converted into a regular
 * expression that matches the expected digit groups. The utility only
 * validates the *format* (i.e., number of digits) and does not enforce
 * calendar‑range constraints, so the test checks only the structural
 * correctness of the generated regex.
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

        // Compile the regex and verify it matches a valid date format
        Pattern pattern = Pattern.compile(regex);
        assertTrue("Regex should match a valid date", pattern.matcher("2023-12-31").matches());

        // The utility does not enforce month/day range validation, therefore
        // strings like "2023-13-01" or "2023-02-30" are expected to match the
        // format as well. We only assert that they *do* match the pattern.
        assertTrue("Regex should match an out‑of‑range month (format only)", pattern.matcher("2023-13-01").matches());
        assertTrue("Regex should match an out‑of‑range day (format only)", pattern.matcher("2023-02-30").matches());

        // Additionally, check that the regex contains the expected digit quantifiers
        // (this is a lightweight sanity check on the conversion logic)
        assertTrue("Regex should contain a 4‑digit year token", regex.contains("\\d{4}"));
        assertTrue("Regex should contain a 2‑digit month token", regex.contains("\\d{2}"));
        assertTrue("Regex should contain a 2‑digit day token", regex.contains("\\d{2}"));
    }
}
