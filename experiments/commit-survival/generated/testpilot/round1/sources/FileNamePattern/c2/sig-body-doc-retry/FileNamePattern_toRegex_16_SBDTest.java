package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_SBDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a mock Context (FileNamePattern only needs it for internal parsing)
        // Pattern contains a literal part, an integer token (%i) and another literal part.
        // Expected regex: literal "mylog-" + "\d+" for %i + literal ".txt"
        String pattern = "mylog-%i.txt";
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        // No need to call start(); the pattern is ready for toRegex() after construction.

        // Act
        String regex = fileNamePattern.toRegex();

        // Assert
        assertEquals("mylog-\\d+.txt", regex);
    }
}
