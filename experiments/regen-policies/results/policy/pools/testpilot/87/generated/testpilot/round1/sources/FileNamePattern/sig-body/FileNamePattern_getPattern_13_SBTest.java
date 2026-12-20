package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getPattern_13_SBTest {

    @Test
    public void testGetPattern() {
        // Arrange: define a pattern string that includes a date token
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";

        // Act: create a FileNamePattern instance with the pattern
        FileNamePattern fileNamePattern = new FileNamePattern(expectedPattern);

        // Assert: getPattern() should return exactly the pattern supplied at construction
        assertEquals("The pattern returned by getPattern() should match the constructor argument",
                     expectedPattern, fileNamePattern.getPattern());
    }
}
