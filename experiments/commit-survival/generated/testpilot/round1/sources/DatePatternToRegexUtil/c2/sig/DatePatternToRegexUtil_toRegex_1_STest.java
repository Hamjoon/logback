package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DatePatternToRegexUtil#toRegex()}.
 */
public class DatePatternToRegexUtil_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a util for a common ISO‑like date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // Act: obtain the generated regular expression
        String regex = util.toRegex();

        // Assert: the regex is not null/empty
        assertNotNull("Generated regex should not be null", regex);
        assertFalse("Generated regex should not be empty", regex.isEmpty());

        // The regex should contain a 4‑digit year part and literal dashes
        assertThat(regex, Matchers.containsString("\\d{4}"));
        assertThat(regex, Matchers.containsString("-"));

        // It should match a valid date
        assertTrue("Regex should match a valid date",
                Pattern.matches(regex, "2023-08-15"));

        // It should reject an invalid month (13) and an invalid day (32)
        assertFalse("Regex should reject an invalid month",
                Pattern.matches(regex, "2023-13-01"));
        assertFalse("Regex should reject an invalid day",
                Pattern.matches(regex, "2023-02-32"));
    }
}
