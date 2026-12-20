package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.DateFormatSymbols;
import java.util.regex.Pattern;

/**
 * Tests for {@link CharSequenceToRegexMapper#getRegexForShortMonths()}.
 */
public class CharSequenceToRegexMapper_getRegexForShortMonths_2_STest {

    @Test
    public void testGetRegexForShortMonths() {
        // Obtain the regex string from the method under test
        String regex = CharSequenceToRegexMapper.getRegexForShortMonths();
        assertNotNull("Returned regex should not be null", regex);
        assertFalse("Returned regex should not be empty", regex.isEmpty());

        // Compile the regex
        Pattern pattern = Pattern.compile(regex);

        // Verify that the pattern matches every short month name for the default locale
        DateFormatSymbols dfs = new DateFormatSymbols();
        String[] shortMonths = dfs.getShortMonths();

        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                // Some locales include an empty 13th entry – ignore it
                continue;
            }
            // Exact case as provided by DateFormatSymbols
            assertTrue("Pattern should match month \"" + month + "\"", pattern.matcher(month).matches());

            // Lower‑case version – the mapper is expected to be case‑insensitive
            assertTrue("Pattern should match lower‑case month \"" + month.toLowerCase() + "\"",
                    pattern.matcher(month.toLowerCase()).matches());
        }

        // A clearly invalid string must not match
        assertFalse("Pattern must not match unrelated string \"FooBar\"",
                pattern.matcher("FooBar").matches());
    }
}
