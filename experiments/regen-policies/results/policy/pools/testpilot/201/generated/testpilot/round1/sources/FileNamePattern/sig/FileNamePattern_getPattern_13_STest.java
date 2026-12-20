package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#getPattern()}.
 */
public class FileNamePattern_getPattern_13_STest {

    @Test
    public void testGetPattern() {
        // Arrange: create a mock Context (FileNamePattern only needs a Context for its constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Use a pattern that contains date, index and compression placeholders
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";

        // Act: instantiate the FileNamePattern and retrieve the pattern
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        String returnedPattern = fileNamePattern.getPattern();

        // Assert: the returned pattern must be exactly the one supplied to the constructor
        assertEquals("The pattern returned by getPattern() should match the original pattern",
                     pattern, returnedPattern);

        // Additional sanity check: a pattern without any conversion specifiers should also be returned unchanged
        String simplePattern = "simple.log";
        FileNamePattern simpleFileNamePattern = new FileNamePattern(simplePattern, mockContext);
        assertEquals("Simple pattern should be returned unchanged",
                     simplePattern, simpleFileNamePattern.getPattern());
    }
}
