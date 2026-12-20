package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SBTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: a pattern that contains a literal, a date token and an integer token
        String pattern = "log-%d{yyyy-MM-dd}.%i.txt";
        Context context = new ContextBase();               // minimal context required by FileNamePattern
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed instant: 2023‑01‑15T00:00:00Z
        Instant fixedInstant = Instant.parse("2023-01-15T00:00:00Z");

        // Act: obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(fixedInstant);

        // Assert: the date part is replaced with the formatted date,
        // the integer token is replaced with the regex group (\\d+),
        // and literals stay unchanged.
        String expected = "log-2023-01-15.(\\d+).txt";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
