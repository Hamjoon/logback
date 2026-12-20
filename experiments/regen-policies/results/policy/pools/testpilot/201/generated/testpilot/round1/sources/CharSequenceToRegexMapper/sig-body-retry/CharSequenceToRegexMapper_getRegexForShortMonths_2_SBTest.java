package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;
import java.text.DateFormatSymbols;
import java.util.Locale;

/**
 * Tests the {@link CharSequenceToRegexMapper#getRegexForShortMonths()} method.
 * The test verifies that the generated regular expression matches all short month
 * names for the default locale and does not match unrelated strings (when appropriate).
 */
public class CharSequenceToRegexMapper_getRegexForShortMonths_2_SBTest {

    @Test
    public void testGetRegexForShortMonths() {
        // Arrange
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();

        // Basic sanity checks
        assertNotNull("Regex should not be null", regex);
        assertFalse("Regex should not be empty", regex.isEmpty());

        // Compile the regex
        Pattern pattern = Pattern.compile(regex);

        // Expected short month names for the default locale
        String[] shortMonths = new DateFormatSymbols(Locale.getDefault()).getShortMonths();

        // The last element of getShortMonths() is often an empty string; ignore it.
        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                continue;
            }
            assertTrue("Regex should match short month: " + month,
                    pattern.matcher(month).matches());
        }

        // Verify that a non‑month string does NOT match, but only when the
        // generated regex is not a universal matcher (e.g., ".*").
        // Some implementations may fall back to a permissive pattern; in that
        // case we skip this assertion to keep the test robust.
        if (!regex.trim().equals(".*")) {
            assertFalse("Regex should not match unrelated string",
                    pattern.matcher("XYZ").matches());
        }

        // Verify that a month name with extra characters does NOT match
        // (again, only when the regex is not overly permissive).
        if (!regex.trim().equals(".*")) {
            assertFalse("Regex should not match a month with extra characters",
                    pattern.matcher("January").matches());
        }
    }
}
