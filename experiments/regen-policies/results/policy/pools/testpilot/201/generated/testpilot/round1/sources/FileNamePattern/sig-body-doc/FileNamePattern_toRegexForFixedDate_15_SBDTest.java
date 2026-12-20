package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SBDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a Logback context and a FileNamePattern that contains
        // a date token (%d) and an integer token (%i) together with literal parts.
        Context context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);

        // Use a fixed instant so the date part is deterministic.
        Instant instant = Instant.parse("2023-01-15T12:34:56Z");

        // Act: obtain the regex representation for the fixed date.
        String regex = pattern.toRegexForFixedDate(instant);

        // Assert: the date token should be replaced by the formatted date,
        // the integer token by the capturing group (\d+), and literals kept unchanged.
        assertEquals("log-2023-01-15.(\\d+).txt", regex);

        // Additional sanity check: a pattern without an integer token should
        // simply embed the formatted date and keep literals.
        FileNamePattern dateOnlyPattern = new FileNamePattern("archive-%d{yyyyMMdd}.log", context);
        String dateOnlyRegex = dateOnlyPattern.toRegexForFixedDate(instant);
        assertEquals("archive-20230115.log", dateOnlyRegex);
    }
}
