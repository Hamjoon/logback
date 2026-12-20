package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class DatePatternToRegexUtil_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: create a util for a common ISO‑like date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // Act: obtain the generated regular expression
        String regex = util.toRegex();

        // Assert: the regex should be the expected digit‑based pattern
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex);

        // Additionally verify that the regex matches a valid date string
        assertTrue(Pattern.matches(regex, "2023-08-15"));

        // and does not match an invalid format
        assertFalse(Pattern.matches(regex, "2023/08/15"));
    }
}
