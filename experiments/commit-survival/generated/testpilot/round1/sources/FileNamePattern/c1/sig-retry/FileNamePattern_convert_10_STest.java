package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link FileNamePattern#convert(Object)}.
 */
public class FileNamePattern_convert_10_STest {

    @Test
    public void testConvert() {
        // Mock a Context – FileNamePattern only needs it for logging; no behaviour is required.
        Context context = Mockito.mock(Context.class);

        // Simple pattern that contains a date conversion token.
        String pattern = "mylog-%d{yyyy-MM-dd}.txt";

        // Create the FileNamePattern instance.
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);
        fileNamePattern.setContext(context); // ensure the ContextAwareBase part is initialised.

        // Build a deterministic Date (2021‑03‑05) in UTC to avoid timezone‑related flakiness.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.MARCH, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Convert the date and verify the formatted file name.
        String converted = fileNamePattern.convert(date);
        assertEquals("mylog-2021-03-05.txt", converted);

        // Verify that a null argument throws IllegalArgumentException (the actual contract of Converter#convert).
        try {
            fileNamePattern.convert(null);
            fail("Expected IllegalArgumentException when passing null to convert()");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
