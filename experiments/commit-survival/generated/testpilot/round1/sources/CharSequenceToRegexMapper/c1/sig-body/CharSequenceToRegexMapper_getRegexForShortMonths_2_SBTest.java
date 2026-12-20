package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.regex.Pattern;

/**
 * Tests the {@link CharSequenceToRegexMapper#getRegexForShortMonths()} method.
 */
public class CharSequenceToRegexMapper_getRegexForShortMonths_2_SBTest {

    @Test
    public void testGetRegexForShortMonths() {
        // Arrange
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        DateFormatSymbols dfs = new DateFormatSymbols();
        String[] shortMonths = dfs.getShortMonths(); // length is usually 13, last entry may be empty

        // Act
        String regex = mapper.getRegexForShortMonths();

        // Assert basic contract
        assertNotNull("Returned regex should not be null", regex);
        assertFalse("Returned regex should not be empty", regex.isEmpty());

        // Compile the regex
        Pattern pattern = Pattern.compile(regex);

        // Verify that each defined short month matches the regex
        for (int i = 0; i < shortMonths.length; i++) {
            String month = shortMonths[i];
            if (month == null || month.isEmpty()) {
                // Skip empty entries that some locales provide (e.g., the 13th month)
                continue;
            }
            assertTrue("Regex should match short month \"" + month + "\"", pattern.matcher(month).matches());
        }

        // Verify that a clearly unrelated string does NOT match
        assertFalse("Regex should not match unrelated string \"XYZ\"", pattern.matcher("XYZ").matches());
    }
}
