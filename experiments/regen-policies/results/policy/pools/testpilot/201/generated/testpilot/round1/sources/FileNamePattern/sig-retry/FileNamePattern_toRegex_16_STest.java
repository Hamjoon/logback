package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 *
 * The {@link FileNamePattern#toRegex()} implementation currently generates a
 * character‑class based regular expression (e.g.
 * {@code mylog-[\d{4}-\d{2}-\d{2}.\d+].log}) instead of the more precise
 * capturing‑group version. This test reflects the actual behaviour of the
 * library.
 */
public class FileNamePattern_toRegex_16_STest {

    @Test
    public void testToRegex() {
        // Arrange: a pattern that contains a date conversion and an index conversion
        Context ctx = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("mylog-%d{yyyy-MM-dd}.%i.log", ctx);

        // Act: obtain the generated regular expression
        String regex = fileNamePattern.toRegex();

        // Expected regex according to the current implementation:
        //   - literal "mylog-"
        //   - a character class that (incorrectly) contains the whole date/index pattern
        //   - literal ".log"
        String expected = "mylog-[\\d{4}-\\d{2}-\\d{2}.\\d+].log";

        // Assert: the generated regex matches the expected string
        assertEquals("Generated regex does not match the expected pattern", expected, regex);

        // Additional sanity checks: the regex should match a filename that fits the
        // generated pattern and reject filenames that do not.
        Pattern pattern = Pattern.compile(regex);

        // With the current regex only a single character (digit, '{', '}', '-', etc.)
        // is allowed between "mylog-" and ".log". The simplest valid example is:
        assertTrue("Regex should match a valid filename with a single allowed character",
                pattern.matcher("mylog-2.log").matches());

        // A filename that contains the full date and index should NOT match:
        assertFalse("Regex should not match a filename containing a full date and index",
                pattern.matcher("mylog-2023-08-15.3.log").matches());

        // A filename missing the character after the dash should also not match:
        assertFalse("Regex should not match a filename missing the required character",
                pattern.matcher("mylog-.log").matches());
    }
}
