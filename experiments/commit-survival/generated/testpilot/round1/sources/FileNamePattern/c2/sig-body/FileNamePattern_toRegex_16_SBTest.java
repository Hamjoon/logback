package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests the {@code toRegex()} method of {@link FileNamePattern}.
 */
public class FileNamePattern_toRegex_16_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: a pattern that contains a literal, a date token and an integer token
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act: obtain the generated regular expression
        String regex = fileNamePattern.toRegex();

        // Assert: the regex must match a correctly‑formatted file name
        Pattern pattern = Pattern.compile(regex);
        assertTrue("Regex should match a valid file name",
                pattern.matcher("log-2023-08-15.12.log").matches());

        // It must NOT match a file name where the date part does not conform to the pattern
        assertFalse("Regex should reject an invalid date format",
                pattern.matcher("log-2023-8-15.12.log").matches());

        // It must NOT match a file name where the integer token contains non‑digits
        assertFalse("Regex should reject a non‑numeric index",
                pattern.matcher("log-2023-08-15.AB.log").matches());

        // The generated regex should contain the expected sub‑expressions
        assertTrue("Regex should contain the integer token placeholder",
                regex.contains("\\d+"));
        assertTrue("Regex should contain a year component (four digits)",
                regex.contains("\\d{4}"));
        assertTrue("Regex should contain month and day components (two digits each)",
                regex.contains("\\d{2}"));
    }
}
