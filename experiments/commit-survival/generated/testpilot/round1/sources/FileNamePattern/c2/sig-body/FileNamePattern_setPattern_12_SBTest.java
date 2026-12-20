package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#setPattern(String)}.
 */
public class FileNamePattern_setPattern_12_SBTest {

    @Test
    public void testSetPattern() {
        // Arrange: create a FileNamePattern with a known initial pattern.
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("initial", mockContext);
        assertEquals("initial", fileNamePattern.getPattern());

        // Act & Assert: setting a pattern with surrounding whitespace should be trimmed.
        fileNamePattern.setPattern("  newPattern  ");
        assertEquals("newPattern", fileNamePattern.getPattern());

        // Act & Assert: setting a null pattern must leave the current pattern unchanged.
        fileNamePattern.setPattern(null);
        assertEquals("newPattern", fileNamePattern.getPattern());

        // Act & Assert: setting a pattern that consists only of whitespace results in an empty string.
        fileNamePattern.setPattern("   ");
        assertEquals("", fileNamePattern.getPattern());
    }
}
