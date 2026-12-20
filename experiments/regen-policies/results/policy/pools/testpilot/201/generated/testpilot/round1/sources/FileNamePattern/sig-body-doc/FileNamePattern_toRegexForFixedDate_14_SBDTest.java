package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

public class FileNamePattern_toRegexForFixedDate_14_SBDTest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a context and a FileNamePattern that contains both %d and %i tokens
        Context context = new ContextBase();
        String pattern = "mylog-%d{yyyy-MM-dd}.%i.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Known date: 2023‑01‑15
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Date knownDate = cal.getTime();

        // Act: obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(knownDate);

        // Assert: the date part is replaced by the formatted date,
        // the integer token is replaced by the capturing group (\d+)
        String expected = "mylog-2023-01-15.(\\d+).txt";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
