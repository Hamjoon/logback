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
        // Arrange: create a mock Context and a sample pattern string
        Context mockContext = Mockito.mock(Context.class);
        String expectedPattern = "mylog-%d{yyyy-MM-dd}.%i.log.gz";

        // Act: instantiate FileNamePattern with the sample pattern
        FileNamePattern fileNamePattern = new FileNamePattern(expectedPattern, mockContext);

        // Assert: getPattern() should return the exact pattern supplied at construction
        assertEquals("The pattern returned by getPattern() should match the one provided to the constructor",
                     expectedPattern, fileNamePattern.getPattern());
    }
}
