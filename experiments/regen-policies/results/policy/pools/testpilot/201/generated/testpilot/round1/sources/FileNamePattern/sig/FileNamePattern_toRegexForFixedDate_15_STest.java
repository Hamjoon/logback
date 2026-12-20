package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a FileNamePattern with a simple date token.
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("app-%d{yyyy-MM-dd}.log", mockContext);
        // The pattern must be started so that internal parsers are initialized.
        fileNamePattern.start();

        // Act: generate the regex for a known instant.
        Instant instant = Instant.parse("2023-01-15T10:20:30Z");
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the date token is replaced by the formatted date and other characters are escaped.
        assertEquals("app-2023-01-15\\.log", regex);
    }
}
