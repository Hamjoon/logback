package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.List;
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

        // Assert – basic sanity checks
        assertNotNull("Returned regex must not be null", regex);
        assertThat("Regex should contain alternation operator '|'", regex, Matchers.containsString("|"));
        assertThat("Regex should start with '('", regex, Matchers.startsWith("("));
        assertThat("Regex should end with ')'", regex, Matchers.endsWith(")"));

        // Build the expected list of short month names for the default locale
        String[] rawMonths = new DateFormatSymbols().getShortMonths();
        List<String> shortMonths = new ArrayList<>();
        for (String m : rawMonths) {
            if (m != null && !m.isEmpty()) {
                shortMonths.add(m);
            }
        }
        assertEquals("There must be 12 short month names", 12, shortMonths.size());

        // Compile the regex and verify it matches each short month name
        Pattern pattern = Pattern.compile(regex);
        for (String month : shortMonths) {
            assertTrue("Regex should match month '" + month + "'", pattern.matcher(month).matches());
        }

        // Verify that a non‑month string does NOT match
        assertFalse("Regex must not match an invalid month name",
                pattern.matcher("Jann").matches());
    }
}
