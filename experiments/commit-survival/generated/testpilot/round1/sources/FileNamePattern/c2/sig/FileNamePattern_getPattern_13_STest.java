package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getPattern_13_STest {

    @Test
    public void testGetPattern() throws ScanException {
        // Arrange: create a Logback context and a sample pattern
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}.%i.gz";

        // Act: instantiate FileNamePattern and retrieve its pattern
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);
        String actualPattern = fileNamePattern.getPattern();

        // Assert: the returned pattern should be exactly the one supplied
        assertEquals("FileNamePattern#getPattern() should return the original pattern string",
                     pattern, actualPattern);
    }
}
