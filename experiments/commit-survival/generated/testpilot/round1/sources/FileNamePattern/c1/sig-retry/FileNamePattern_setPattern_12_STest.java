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
        // Arrange: create a FileNamePattern with a dummy context.
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("initialPattern", context);

        // Act: set a valid pattern.
        String validPattern = "log-%d{yyyy-MM-dd}.%i.txt";
        fileNamePattern.setPattern(validPattern);

        // Assert: the internal pattern string is updated.
        assertEquals("The pattern should be updated to the new valid value",
                validPattern, fileNamePattern.getPattern());

        // Act: set an invalid pattern (missing a closing brace).
        String invalidPattern = "log-%d{yyyy-MM-dd"; // missing closing brace
        fileNamePattern.setPattern(invalidPattern);

        // Assert: the pattern field is still updated (setPattern does not throw,
        // it only logs the error internally). We verify that the stored pattern
        // now equals the invalid one.
        assertEquals("The pattern should be updated even if it is syntactically invalid",
                invalidPattern, fileNamePattern.getPattern());
    }
}
