package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_convert_10_STest {

    @Test
    public void testConvert() {
        // Arrange: create a Logback context and a FileNamePattern that contains a date token.
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed point in time (the Unix epoch) so the expected result is deterministic.
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT

        // Act: convert the date using the pattern.
        String result = fileNamePattern.convert(epoch);

        // Assert: the result should contain the formatted date according to the pattern.
        assertEquals("log-1970-01-01.txt", result);

        // Additional sanity checks: converting a different date yields the expected string.
        Date later = new Date(1609459200000L); // 2021-01-01 00:00:00 GMT
        String laterResult = fileNamePattern.convert(later);
        assertEquals("log-2021-01-01.txt", laterResult);

        // Converting a non‑Date object should fall back to the object's toString().
        String stringObj = "myString";
        String stringResult = fileNamePattern.convert(stringObj);
        // The pattern does not contain any conversion specifier for a plain string,
        // so the raw object string is returned unchanged.
        assertEquals(stringObj, stringResult);
    }
}
