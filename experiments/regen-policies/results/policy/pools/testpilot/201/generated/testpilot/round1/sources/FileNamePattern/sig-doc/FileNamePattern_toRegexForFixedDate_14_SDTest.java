package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.util.Date)}.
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

        // Expected regex: the date part is rendered literally, the %i part becomes \d+,
        // and all regex meta‑characters (the dots) are escaped.
        String expectedRegex = "log-2023-01-15\\.\\d+\\.log";

        assertEquals("The generated regex does not match the expected value.", expectedRegex, regex);

        // Verify that the regex matches a filename that conforms to the pattern.
        assertTrue("Regex should match a valid filename.",
                Pattern.matches(regex, "log-2023-01-15.5.log"));
        assertTrue("Regex should match a filename with a multi‑digit index.",
                Pattern.matches(regex, "log-2023-01-15.123.log"));

        // And that it does NOT match a filename with a different date.
        assertFalse("Regex must not match a filename with a different date.",
                Pattern.matches(regex, "log-2023-01-16.5.log"));
    }
}
