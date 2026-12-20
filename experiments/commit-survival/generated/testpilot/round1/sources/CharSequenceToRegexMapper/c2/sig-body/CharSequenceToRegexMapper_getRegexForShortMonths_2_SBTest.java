package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests for {@link CharSequenceToRegexMapper#getRegexForShortMonths()}.
 */
public class CharSequenceToRegexMapper_getRegexForShortMonths_2_SBTest {

    @Test
    public void testGetRegexForShortMonths() {
        // Arrange
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Act
        String regex = mapper.getRegexForShortMonths();

        // Expected regex for the default (US) short month names
        String expected = "(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)";

        // Assert exact string representation
        assertEquals("The generated regex should match the expected pattern string.", expected, regex);

        // Additionally verify that the regex actually matches each short month name
        Pattern pattern = Pattern.compile(regex);
        String[] shortMonths = {
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        for (String month : shortMonths) {
            assertTrue("Regex should match month: " + month, pattern.matcher(month).matches());
        }

        // And verify that a non‑month string does not match
        assertFalse("Regex should not match an unrelated string.", pattern.matcher("XYZ").matches());
    }
}
