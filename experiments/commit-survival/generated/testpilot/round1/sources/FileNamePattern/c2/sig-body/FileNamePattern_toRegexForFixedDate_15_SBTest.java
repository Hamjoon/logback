package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_SBTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a pattern that contains a literal, a date token and an integer token.
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed instant so the date part is predictable.
        Instant instant = Instant.parse("2023-01-15T10:20:30Z");

        // Act: generate the regex for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the regex should contain the formatted date and the integer placeholder.
        String expected = "log-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
