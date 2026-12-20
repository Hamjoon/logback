package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests the {@link FileNamePattern#convert(Object)} method.
 * The test builds a {@link FileNamePattern} with a mixture of literal text
 * and a date conversion token, supplies a known {@link Date} instance and
 * verifies that the resulting file name matches the expected string.
 */
public class FileNamePattern_convert_10_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a Logback context and a FileNamePattern that contains
        // a literal part ("log-"), a date conversion ("%d{yyyy-MM-dd}") and another
        // literal part (".txt").
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);

        // Use a fixed date: 2020‑01‑15. The month is zero‑based in Calendar.
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15);
        Date fixedDate = cal.getTime();

        // Act: invoke the convert method with the fixed date.
        String actual = fileNamePattern.convert(fixedDate);

        // Assert: the output should be the literal parts combined with the formatted date.
        assertEquals("log-2020-01-15.txt", actual);
    }
}
