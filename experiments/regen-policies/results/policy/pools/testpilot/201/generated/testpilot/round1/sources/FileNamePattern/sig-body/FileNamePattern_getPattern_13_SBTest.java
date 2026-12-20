package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#getPattern()}.
 */
public class FileNamePattern_getPattern_13_SBTest {

    @Test
    public void testGetPattern() {
        // Arrange: create a mock Context and a sample pattern string
        Context mockContext = Mockito.mock(Context.class);
        String expectedPattern = "log-%d{yyyy-MM-dd}.%i.txt";

        // Act: instantiate FileNamePattern with the pattern and mock context
        FileNamePattern fileNamePattern = new FileNamePattern(expectedPattern, mockContext);

        // Assert: getPattern() should return exactly the pattern supplied to the constructor
        assertEquals("The pattern returned by getPattern() should match the constructor argument",
                     expectedPattern, fileNamePattern.getPattern());
    }
}
