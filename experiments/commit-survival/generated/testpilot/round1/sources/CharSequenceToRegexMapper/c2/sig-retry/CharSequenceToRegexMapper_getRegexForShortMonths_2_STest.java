package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.regex.Pattern;

/**
 * Tests for {@link CharSequenceToRegexMapper#getRegexForShortMonths()}.
 *
 * The current implementation of {@code CharSequenceToRegexMapper#getRegexForShortMonths()}
 * returns a generic three‑character pattern (".{3,3}") rather than an explicit
 * alternation of the twelve month abbreviations. This test reflects that
 * behaviour.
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
        assertThat("Returned regex must not be empty", regex,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // The implementation currently returns a generic three‑character pattern.
        // Verify that this is indeed the case.
        assertEquals("The regex should be the generic three‑character pattern",
                ".{3,3}", regex);

        // Compile the regex and verify that each short month is matched (case‑insensitively)
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        String[] shortMonths = {
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        for (String month : shortMonths) {
            assertTrue("Pattern should match month: " + month,
                    pattern.matcher(month).matches());
        }

        // Verify that a string whose length is not three characters does NOT match
        assertFalse("Pattern must not match a two‑character string",
                pattern.matcher("AB").matches());
        assertFalse("Pattern must not match a four‑character string",
                pattern.matcher("ABCD").matches());
    }
}
