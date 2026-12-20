package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toString()}.
 */
public class FileNamePattern_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Context and a sample pattern
        Context mockContext = Mockito.mock(Context.class);
        String pattern = "log-%d{yyyy-MM-dd}.%i.log.gz";

        // Act: instantiate FileNamePattern and invoke toString()
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        String result = fileNamePattern.toString();

        // Assert: the returned string must be exactly the original pattern
        assertEquals("FileNamePattern.toString() should return the original pattern",
                     pattern, result);
    }
}
