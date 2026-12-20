package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.time.Instant;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a context and a FileNamePattern that contains a date (%d) and an index (%i)
        Context context = new ContextBase();
        String pattern = "test-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a known instant – the date part should be rendered as 2023-01-15
        Instant instant = Instant.parse("2023-01-15T12:34:56Z");

        // Act: obtain the regex for the fixed date
        String actualRegex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the date part is replaced with the formatted date and the %i placeholder
        // becomes a capturing group for one or more digits. Dots are not escaped by the
        // current implementation, so the expected regex reflects that.
        String expectedRegex = "test-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expectedRegex, actualRegex);
    }
}
