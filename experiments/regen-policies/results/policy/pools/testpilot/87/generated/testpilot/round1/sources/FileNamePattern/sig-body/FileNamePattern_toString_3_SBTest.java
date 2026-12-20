package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FileNamePattern_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: define a pattern string and a mock Context
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        Context mockContext = Mockito.mock(Context.class);

        // Act: create the FileNamePattern instance
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Assert: toString should return the original pattern string
        assertEquals("The toString() method should return the original pattern",
                     pattern, fileNamePattern.toString());
    }
}
