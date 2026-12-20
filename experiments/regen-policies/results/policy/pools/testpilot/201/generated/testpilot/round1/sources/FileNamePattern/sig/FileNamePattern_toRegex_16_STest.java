package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_STest {

    @Test
    public void testToRegex() {
        // Arrange: a pattern that contains a date conversion and an index conversion
        Context ctx = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("mylog-%d{yyyy-MM-dd}.%i.log", ctx);

        // Act: obtain the generated regular expression
        String regex = fileNamePattern.toRegex();

        // Expected regex:
        //   - the literal "mylog-"
        //   - a date expressed as four digits, a dash, two digits, a dash, two digits
        //   - a literal dot
        //   - an integer index (one or more digits)
        //   - a literal ".log"
        String expected = "mylog-(\\d{4})-(\\d{2})-(\\d{2})\\.(\\d+)\\.log";

        // Assert: the generated regex matches the expected string
        assertEquals("Generated regex does not match the expected pattern", expected, regex);

        // Additional sanity checks: the regex should match a correct filename and reject an incorrect one
        Pattern pattern = Pattern.compile(regex);
        assertTrue("Regex should match a valid filename",
                pattern.matcher("mylog-2023-08-15.3.log").matches());
        assertFalse("Regex should not match a filename missing the index part",
                pattern.matcher("mylog-2023-08-15.log").matches());
        assertFalse("Regex should not match a filename with an invalid date format",
                pattern.matcher("mylog-23-8-15.3.log").matches());
    }
}
