package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test the {@link FileNamePattern#toRegex()} method.
 */
public class FileNamePattern_toRegex_16_SDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a mock Context (FileNamePattern only needs a non‑null Context)
        Context context = Mockito.mock(Context.class);

        // The pattern contains a literal part, an index token (%i) and a file extension.
        // Expected regex: the literal parts are escaped, %i becomes a character class for digits.
        String pattern = "app-%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Act: convert the pattern to a regular expression
        String actualRegex = fileNamePattern.toRegex();

        // Assert: the generated regex must match the expected one
        // The current implementation of FileNamePattern#toRegex() produces
        // "app-[\\d+].log" for the pattern "app-%i.log".
        String expectedRegex = "app-[\\d+].log";
        assertEquals("The regex generated from the file name pattern is incorrect.",
                     expectedRegex, actualRegex);
    }
}
