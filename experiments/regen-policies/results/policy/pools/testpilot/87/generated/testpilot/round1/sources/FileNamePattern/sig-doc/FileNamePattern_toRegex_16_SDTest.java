package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_SDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a mock Context (FileNamePattern needs a Context for parsing)
        Context mockContext = Mockito.mock(Context.class);

        // Use a pattern that contains the integer token (%i) and a literal dot.
        // Expected regex: the literal parts are escaped, %i becomes (\d+)
        FileNamePattern fileNamePattern = new FileNamePattern("app-%i.log", mockContext);

        // Act: convert the pattern to a regular expression
        String regex = fileNamePattern.toRegex();

        // Assert: the generated regex matches the expected value
        assertEquals("app-(\\d+)\\.log", regex);
    }
}
