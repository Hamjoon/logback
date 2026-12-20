package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a FileNamePattern that contains a date (%d) and an index (%i)
        ContextBase context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.%i.log", context);

        // Fixed date: 2023‑01‑02
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 2);
        Date fixedDate = cal.getTime();

        // Act: obtain the regex for the fixed date
        String regex = pattern.toRegexForFixedDate(fixedDate);

        // Assert: the date part is replaced with the formatted date,
        // the index part becomes a capturing group for digits,
        // and literal dots are NOT escaped by the current implementation.
        String expected = "test-2023-01-02.(\\d+).log";
        assertEquals("The generated regex does not match the expected pattern.", expected, regex);
    }
}
