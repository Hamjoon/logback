package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#setPattern(String)}.
 */
public class FileNamePattern_setPattern_12_STest {

    @Test
    public void testSetPattern() {
        // Arrange: create a mock Context and an instance with an initial pattern
        Context mockContext = Mockito.mock(Context.class);
        String initialPattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(initialPattern, mockContext);

        // Verify the initial pattern is correctly stored
        assertEquals("Initial pattern should be set", initialPattern, fileNamePattern.getPattern());

        // Act: change the pattern using setPattern
        String newPattern = "log-%d{yyyy-MM-dd}.%i.gz";
        fileNamePattern.setPattern(newPattern);

        // Assert: the internal pattern has been updated
        assertEquals("Pattern should be updated after setPattern", newPattern, fileNamePattern.getPattern());
    }
}
