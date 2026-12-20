package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FileNamePattern_getPattern_13_SBTest {

    @Test
    public void testGetPattern() throws ScanException {
        // Arrange: define a pattern and a mock Context
        String pattern = "log-%d{yyyy-MM-dd}.%i.txt";
        Context mockContext = Mockito.mock(Context.class);

        // Act: create the FileNamePattern instance
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Assert: getPattern() should return the original pattern string
        assertEquals("The pattern returned by getPattern() should match the one supplied to the constructor",
                     pattern, fileNamePattern.getPattern());
    }
}
