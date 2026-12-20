package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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

        // Assert – basic sanity
        assertNotNull("Returned regex must not be null", regex);
        assertThat("Returned regex must not be empty", regex, Matchers.not(Matchers.isEmptyOrNullString()));

        // The regex should contain all short month abbreviations
        String[] shortMonths = {
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        for (String month : shortMonths) {
            assertThat("Regex should contain month abbreviation: " + month,
                    regex, Matchers.containsString(month));
        }

        // The regex should use alternation (the '|' character) to separate the alternatives
        assertThat("Regex should contain alternation operator '|'", regex, Matchers.containsString("|"));

        // Compile the regex and verify that each short month is matched (case‑insensitively)
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        for (String month : shortMonths) {
            assertTrue("Pattern should match month: " + month,
                    pattern.matcher(month).find());
        }

        // Verify that a clearly unrelated string does NOT match
        assertFalse("Pattern must not match unrelated text",
                pattern.matcher("XYZ").find());
    }
}
