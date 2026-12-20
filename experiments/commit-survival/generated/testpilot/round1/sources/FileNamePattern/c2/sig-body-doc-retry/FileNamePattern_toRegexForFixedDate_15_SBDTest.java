package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.time.Instant;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_SBDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: a pattern containing a date token (%d) and an integer token (%i)
        // The date token is forced to UTC to make the test deterministic.
        String pattern = "log-%d{yyyy-MM-dd, UTC}.%i.txt";
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a known instant (2023‑01‑15T12:34:56Z). In UTC this formats to "2023-01-15".
        Instant instant = Instant.parse("2023-01-15T12:34:56Z");

        // Act: obtain the regex for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the date part is replaced by the formatted date,
        // the integer token is replaced by the capturing group (\d+),
        // and literals are left unchanged (dots are not escaped by the current implementation).
        String expected = "log-2023-01-15.(\\d+).txt";
        assertEquals(expected, regex);
    }
}
