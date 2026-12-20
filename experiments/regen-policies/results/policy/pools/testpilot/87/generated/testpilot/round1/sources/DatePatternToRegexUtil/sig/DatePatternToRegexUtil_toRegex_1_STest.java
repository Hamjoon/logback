package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class DatePatternToRegexUtil_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Given a simple ISO‑like date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // When converting the pattern to a regular expression
        String regex = util.toRegex();

        // Then the generated regex should correspond to four digits, a dash,
        // two digits, a dash and two digits.
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex);

        // And it should match a valid date string
        assertTrue(java.util.regex.Pattern.matches(regex, "2023-12-31"));

        // While it must reject an incorrectly formatted date string
        assertFalse(java.util.regex.Pattern.matches(regex, "2023/12/31"));
    }
}
