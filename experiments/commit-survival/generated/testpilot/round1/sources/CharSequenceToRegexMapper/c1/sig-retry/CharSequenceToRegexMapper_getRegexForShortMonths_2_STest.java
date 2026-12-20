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
        // Arrange
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Act
        String regex = mapper.getRegexForShortMonths();

        // Assert – basic sanity checks
        assertNotNull("Returned regex must not be null", regex);
        assertFalse("Returned regex must not be empty", regex.isEmpty());

        // Compile the regex – it must be a valid pattern
        Pattern pattern = Pattern.compile(regex);

        // Verify that each short month name (as provided by the JDK) matches the pattern
        String[] shortMonths = new DateFormatSymbols().getShortMonths();
        // The array may contain a trailing empty element for the 13th month; ignore empties.
        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                continue;
            }
            assertTrue("Month \"" + month + "\" should match regex \"" + regex + "\"",
                    pattern.matcher(month).matches());
        }

        // Verify that a clearly non‑month string does NOT match
        assertFalse("Random string should not match the month regex",
                pattern.matcher("XYZ").matches());
    }
}
