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
        // Arrange – create a mock Context required by the FileNamePattern constructor
        Context mockContext = Mockito.mock(Context.class);

        // First pattern containing a date token and an index token
        String pattern1 = "mylog-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern1 = new FileNamePattern(pattern1, mockContext);

        // Act & Assert – the getter should return exactly the pattern supplied to the constructor
        assertEquals("The pattern should be returned unchanged", pattern1, fileNamePattern1.getPattern());

        // Second pattern containing an escaped percent sign (%%) – the getter still returns the raw pattern
        String pattern2 = "mylog-%%d.log";
        FileNamePattern fileNamePattern2 = new FileNamePattern(pattern2, mockContext);
        assertEquals("Escaped percent signs should be preserved in the returned pattern", pattern2,
                fileNamePattern2.getPattern());
    }
}
