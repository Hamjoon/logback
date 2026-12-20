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
        // Arrange: create a mock Context (FileNamePattern only needs a Context for logging)
        Context mockContext = Mockito.mock(Context.class);
        String expectedPattern = "mylog-%d{yyyy-MM-dd}.%i.log";

        // Act: instantiate the FileNamePattern and retrieve the pattern
        FileNamePattern fileNamePattern = new FileNamePattern(expectedPattern, mockContext);
        String actualPattern = fileNamePattern.getPattern();

        // Assert: the returned pattern must be exactly the one supplied to the constructor
        assertEquals("FileNamePattern#getPattern() should return the original pattern string",
                     expectedPattern, actualPattern);
    }
}
