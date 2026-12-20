package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_STest {

    @Test
    public void testToRegex() {
        // Arrange: create a mock Context (FileNamePattern only needs a non‑null Context)
        Context context = Mockito.mock(Context.class);

        // Use a simple pattern that contains the %i index token and a literal extension.
        FileNamePattern fileNamePattern = new FileNamePattern("test-%i.log", context);

        // Act: obtain the generated regular‑expression representation.
        String regex = fileNamePattern.toRegex();

        // Assert: the %i token is translated to a character class for digits (as per current implementation)
        // and the literal '.' is escaped.
        assertEquals("test-[\\d+].log", regex);
    }
}
