package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_convert_10_STest {

    @Test
    public void testConvert() {
        // Arrange: create a simple pattern that contains only a date conversion
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);

        // Use the epoch (1970‑01‑01) so the expected result is deterministic
        Date epoch = new Date(0L);

        // Act: convert the date according to the pattern
        String result = fileNamePattern.convert(epoch);

        // Assert: the result should match the pattern with the formatted date
        assertEquals("test-1970-01-01.log", result);
    }
}
