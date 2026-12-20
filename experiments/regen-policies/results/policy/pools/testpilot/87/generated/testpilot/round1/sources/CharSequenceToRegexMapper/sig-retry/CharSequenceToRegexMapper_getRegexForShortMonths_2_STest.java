package ch.qos.logback.core.util;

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
        // obtain an instance of the mapper (the method is non‑static)
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();

        assertNotNull("Returned regex should not be null", regex);
        assertFalse("Returned regex should not be empty", regex.isEmpty());

        // compile the regex case‑insensitively – the mapper is expected to be case‑insensitive
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);

        // verify that the pattern matches every short month name for the default locale
        DateFormatSymbols dfs = new DateFormatSymbols();
        String[] shortMonths = dfs.getShortMonths();

        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                // some locales include an empty 13th entry – ignore it
                continue;
            }
            // exact case as provided by DateFormatSymbols
            assertTrue("Pattern should match month \"" + month + "\"",
                    pattern.matcher(month).matches());

            // lower‑case version – the mapper is expected to be case‑insensitive
            assertTrue("Pattern should match lower‑case month \"" + month.toLowerCase() + "\"",
                    pattern.matcher(month.toLowerCase()).matches());
        }

        // a clearly invalid string must not match
        assertFalse("Pattern must not match unrelated string \"FooBar\"",
                pattern.matcher("FooBar").matches());
    }
}
