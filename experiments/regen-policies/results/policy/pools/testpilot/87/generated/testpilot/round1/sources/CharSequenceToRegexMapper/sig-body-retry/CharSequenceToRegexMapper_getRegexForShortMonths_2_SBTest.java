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
 *
 * The implementation of {@code getRegexForShortMonths()} may return either a
 * concrete alternation of the short month names (e.g. "(Jan|Feb|…)") or a
 * generic pattern that matches any three‑character string (e.g. ".{3,3}").
 * This test therefore only asserts the behaviour that is guaranteed by the
 * contract: the regex must match all short month names of the default locale
 * and must not match a clearly invalid month name.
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
        // The regex may be a concrete alternation (contains '|') or a generic
        // pattern (e.g. ".{3,3}").  Both are acceptable, so we only verify that it
        // is a non‑empty string.
        assertFalse("Returned regex must not be empty", regex.isEmpty());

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
            assertTrue("Regex should match month '" + month + "'",
                    pattern.matcher(month).matches());
        }

        // Verify that a non‑month string does NOT match
        assertFalse("Regex must not match an invalid month name",
                pattern.matcher("Jann").matches());
    }
}
