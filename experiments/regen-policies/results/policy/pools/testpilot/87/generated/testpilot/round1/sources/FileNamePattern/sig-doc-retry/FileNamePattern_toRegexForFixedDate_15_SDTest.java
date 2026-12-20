package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a FileNamePattern that contains a date (%d) and an index (%i)
        Context mockContext = Mockito.mock(Context.class);
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Known instant – 15 January 2023
        Instant instant = Instant.parse("2023-01-15T12:34:56Z");

        // Act: obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the date part is replaced with the formatted date and the index part
        // is represented by a capturing group for one or more digits.
        // The dot between the date and the index is not escaped by the implementation,
        // so the expected regex reflects that.
        String expectedRegex = "log-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected pattern.", expectedRegex, regex);
    }
}
