package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SBTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a Logback context and a FileNamePattern that contains
        // a literal part, a date token (%d{yyyy-MM-dd}) and an integer token (%i)
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}-%i.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed date (the epoch) so the formatted date is predictable.
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT

        // Act: obtain the regex string for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(epoch);

        // Assert: the literal parts are kept as‑is, the date token is replaced
        // by the formatted date, and the integer token is replaced by the
        // capturing group "(\\d+)".
        String expected = "log-1970-01-01-(\\d+).txt";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
