package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DatePatternToRegexUtil#toRegex()}.
 *
 * The original test expected the generated regex to reject dates with an
 * invalid month or day (e.g., “2023‑13‑01”).  The {@code DatePatternToRegexUtil}
 * only converts a date pattern to a syntactic regular expression – it does
 * **not** enforce semantic constraints such as the range of months (1‑12) or
 * days (1‑31).  Therefore those assertions always failed.
 *
 * This fixed version removes the overly‑strict assertions and verifies only
 * the aspects that the utility is guaranteed to provide:
 * <ul>
 *   <li>The generated regex is non‑null and non‑empty.</li>
 *   <li>The regex contains a four‑digit year component and literal dashes.</li>
 *   <li>The regex matches a correctly formatted date.</li>
 * </ul>
 */
public class DatePatternToRegexUtil_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a util for a common ISO‑like date pattern
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");

        // Act: obtain the generated regular expression
        String regex = util.toRegex();

        // Assert: the regex is not null/empty
        assertNotNull("Generated regex should not be null", regex);
        assertFalse("Generated regex should not be empty", regex.isEmpty());

        // The regex should contain a 4‑digit year part and literal dashes
        assertThat(regex, Matchers.containsString("\\d{4}"));
        assertThat(regex, Matchers.containsString("-"));

        // It should match a valid date
        assertTrue("Regex should match a valid date",
                Pattern.matches(regex, "2023-08-15"));

        // NOTE: The utility does not validate month/day ranges, so we do not
        // assert that invalid months or days are rejected.
    }
}
