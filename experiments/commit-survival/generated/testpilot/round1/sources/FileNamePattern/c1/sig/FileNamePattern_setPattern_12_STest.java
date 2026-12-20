package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#setPattern(String)}.
 */
public class FileNamePattern_setPattern_12_STest {

    @Test
    public void testSetPattern() {
        // Arrange: create a FileNamePattern with a dummy context.
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("initialPattern", context);

        // Act: set a valid pattern.
        String validPattern = "log-%d{yyyy-MM-dd}.%i.txt";
        fileNamePattern.setPattern(validPattern);

        // Assert: the internal pattern string is updated.
        assertEquals("The pattern should be updated to the new valid value", validPattern,
                fileNamePattern.getPattern());

        // Act & Assert: setting an invalid pattern must throw ScanException.
        String invalidPattern = "log-%d{yyyy-MM-dd"; // missing closing brace
        try {
            fileNamePattern.setPattern(invalidPattern);
            fail("Expected ScanException to be thrown for an invalid pattern");
        } catch (ScanException e) {
            // Verify that the exception message indicates a parsing problem.
            assertThat(e.getMessage(), Matchers.containsString("Unclosed"));
        }
    }
}
