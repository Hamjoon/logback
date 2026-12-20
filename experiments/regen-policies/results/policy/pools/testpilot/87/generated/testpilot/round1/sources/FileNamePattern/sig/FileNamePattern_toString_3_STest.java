package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link FileNamePattern#toString()} method.
 */
public class FileNamePattern_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a pattern string that includes date and index placeholders
        String pattern = "mylog-%d{yyyy-MM-dd}.%i.log.gz";

        // Use a mock Context because FileNamePattern requires one but does not use it for toString()
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the FileNamePattern
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Assert: toString() should return the original pattern unchanged
        assertEquals("FileNamePattern.toString() should return the original pattern",
                     pattern, fileNamePattern.toString());
    }
}
