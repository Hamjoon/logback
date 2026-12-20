package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_convert_10_STest {

    @Test
    public void testConvert() {
        // Pattern with a date conversion token
        String pattern = "log-%d{yyyy-MM-dd}.txt";

        // Create the FileNamePattern instance and attach a real Context
        FileNamePattern fileNamePattern = new FileNamePattern(pattern);
        Context context = new ContextBase();
        fileNamePattern.setContext(context);

        // Use a known date (the epoch) so the expected output is deterministic
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 UTC

        // Perform the conversion
        String result = fileNamePattern.convert(epoch);

        // Verify that the pattern was correctly expanded
        assertEquals("log-1970-01-01.txt", result);
    }
}
