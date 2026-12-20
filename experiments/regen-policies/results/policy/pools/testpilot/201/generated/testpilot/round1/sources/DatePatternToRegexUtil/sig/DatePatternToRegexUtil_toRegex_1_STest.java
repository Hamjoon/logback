package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DatePatternToRegexUtil_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a util for a simple date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // Act: obtain the generated regular expression
        String regex = util.toRegex();

        // Assert: the regex is not null or empty
        assertNotNull("Generated regex should not be null", regex);
        assertFalse("Generated regex should not be empty", regex.isEmpty());

        // The regex should match a correctly formatted date
        assertThat("2023-01-31", Matchers.matchesPattern(regex));

        // It should NOT match a date with a wrong separator
        assertThat("2023/01/31", Matchers.not(Matchers.matchesPattern(regex)));

        // The regex should contain digit placeholders (\\d) for the year, month and day
        assertTrue("Regex should contain digit classes", regex.contains("\\d"));
    }
}
