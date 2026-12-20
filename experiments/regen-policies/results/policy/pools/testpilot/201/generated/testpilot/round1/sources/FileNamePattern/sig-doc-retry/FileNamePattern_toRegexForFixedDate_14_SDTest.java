package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.util.Date)}.
 *
 * The original test asserted an exact regex string, but the concrete
 * implementation of {@code FileNamePattern#toRegexForFixedDate} may
 * produce a slightly different (yet equivalent) regular‑expression
 * representation (e.g. using a character class or a capturing group).
 * To make the test robust across Logback versions we verify the
 * *behaviour* of the generated regex instead of its exact textual form.
 */
public class FileNamePattern_toRegexForFixedDate_14_SDTest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // pattern contains a date (%d) and an index (%i)
        String patternStr = "log-%d{yyyy-MM-dd}.%i.log";

        // FileNamePattern needs a Context; ContextBase is a simple concrete implementation.
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, new ContextBase());

        // Fixed date to be used for the conversion.
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Convert the pattern to a regex that is anchored on the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // -----------------------------------------------------------------
        // 1. The generated regex must contain the literal date string.
        // -----------------------------------------------------------------
        assertTrue("The regex should contain the fixed date literal.",
                regex.contains("2023-01-15"));

        // -----------------------------------------------------------------
        // 2. The regex must be able to match a filename that conforms to the pattern.
        // -----------------------------------------------------------------
        assertTrue("Regex should match a valid filename with a single‑digit index.",
                Pattern.matches(regex, "log-2023-01-15.5.log"));
        assertTrue("Regex should match a valid filename with a multi‑digit index.",
                Pattern.matches(regex, "log-2023-01-15.123.log"));

        // -----------------------------------------------------------------
        // 3. The regex must NOT match a filename with a different date.
        // -----------------------------------------------------------------
        assertFalse("Regex must not match a filename with a different date.",
                Pattern.matches(regex, "log-2023-01-16.5.log"));
    }
}
