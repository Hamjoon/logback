package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class DatePatternToRegexUtil_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        // Simple date pattern
        DatePatternToRegexUtil dateUtil1 = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex1 = dateUtil1.toRegex();
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex1);

        // Date‑time pattern with literals and escaped characters
        DatePatternToRegexUtil dateUtil2 = new DatePatternToRegexUtil("yyyy/MM/dd HH:mm:ss.SSS");
        String regex2 = dateUtil2.toRegex();
        assertEquals("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}", regex2);

        // Pattern containing a literal single quote (escaped by two quotes in SimpleDateFormat)
        DatePatternToRegexUtil dateUtil3 = new DatePatternToRegexUtil("yyyy-MM-dd'T'HH:mm:ss");
        String regex3 = dateUtil3.toRegex();
        assertEquals("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}", regex3);
    }
}
