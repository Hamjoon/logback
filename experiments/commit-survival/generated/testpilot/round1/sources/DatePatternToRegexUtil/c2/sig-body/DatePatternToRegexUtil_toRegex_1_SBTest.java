package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class DatePatternToRegexUtil_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: a typical ISO‑like date pattern
        String pattern = "yyyy-MM-dd HH:mm:ss,SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        // Act: convert the pattern to a regular expression
        String actualRegex = util.toRegex();

        // Assert: the generated regex should match the expected structure.
        //   yyyy -> \d{4}
        //   MM   -> \d{2}
        //   dd   -> \d{2}
        //   HH   -> \d{2}
        //   mm   -> \d{2}
        //   ss   -> \d{2}
        //   SSS  -> \d{3}
        //   literals (space, '-', ':', ',') are kept as‑is.
        String expectedRegex = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2},\\d{3}";
        assertEquals("Regex conversion did not match expected output", expectedRegex, actualRegex);
    }
}
