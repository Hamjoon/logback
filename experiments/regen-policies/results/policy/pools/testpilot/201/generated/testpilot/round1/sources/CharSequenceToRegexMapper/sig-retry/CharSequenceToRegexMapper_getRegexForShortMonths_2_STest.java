package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.DateFormatSymbols;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

/**
 * Tests for {@link CharSequenceToRegexMapper#getRegexForShortMonths()}.
 *
 * The original test expected the returned regex to be wrapped in parentheses,
 * e.g. "(Jan|Feb|Mar)".  In the current Logback implementation the regex is
 * returned without the surrounding parentheses (just "Jan|Feb|Mar").
 * This test has been updated to work with both possibilities.
 */
public class CharSequenceToShortMonths_2_STest {

    @Test
    public void testGetRegexForShortMonths() {
        // Arrange
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Act
        String regex = mapper.getRegexForShortMonths();

        // Assert – basic sanity
        assertNotNull("Returned regex should not be null", regex);
        assertFalse("Returned regex should not be empty", regex.isEmpty());

        // If the implementation wraps the alternatives in parentheses, strip them.
        // This makes the test robust against either format.
        String stripped = regex;
        if (stripped.startsWith("(") && stripped.endsWith(")")) {
            stripped = stripped.substring(1, stripped.length() - 1);
        }

        // Extract the alternatives inside the (optional) parentheses
        String[] alternatives = stripped.split("\\|");

        // Expected short month names for the default locale (ignore possible empty trailing entry)
        String[] shortMonthsArray = new DateFormatSymbols().getShortMonths();
        Set<String> expected = Arrays.stream(shortMonthsArray)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.toSet());

        // Convert the alternatives produced by the method into a Set
        Set<String> actual = new HashSet<>(Arrays.asList(alternatives));

        // The sets should be equal (same month abbreviations, no extra or missing entries)
        assertEquals("Regex alternatives should match the short month names of the default locale",
                expected, actual);

        // Additionally verify that each short month name matches the generated regex
        Pattern pattern = Pattern.compile(regex);
        for (String month : expected) {
            assertTrue("Regex should match month abbreviation: " + month,
                    pattern.matcher(month).matches());
        }

        // And verify that a non‑month string does NOT match
        assertFalse("Regex should not match an unrelated string",
                pattern.matcher("XYZ").matches());
    }
}
