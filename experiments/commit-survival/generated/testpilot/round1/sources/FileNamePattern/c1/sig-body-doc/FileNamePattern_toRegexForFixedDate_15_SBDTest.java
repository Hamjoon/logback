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
        // a date token (%d) with an explicit UTC timezone and an integer token (%i).
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd,UTC}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed instant so the expected date string is deterministic.
        Instant instant = Instant.parse("2023-08-01T12:34:56Z");

        // Act: obtain the regex for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // The date part should be formatted as 2023-08-01 (UTC) and the integer
        // token should be replaced by the capturing group (\d+).
        String expected = "log-2023-08-01.(\\d+).log";

        // Assert: the generated regex matches the expected string.
        assertEquals("Regex generated for fixed date does not match expected value", expected, regex);
    }
}
