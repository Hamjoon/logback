package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // pattern contains a date (%d) and an index (%i)
        String pattern = "test-%d{yyyy-MM-dd}.%i.log";

        // create a proper Context (ContextBase) for the FileNamePattern parser
        Context context = new ContextBase();

        // create a FileNamePattern instance with the valid context
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // fixed date: 2021‑01‑05
        Calendar cal = new GregorianCalendar(2021, Calendar.JANUARY, 5);
        Date fixedDate = cal.getTime();

        // invoke the method under test
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Expected regex:
        // - the date part is replaced by the literal "2021-01-05"
        // - the '.' characters are escaped
        // - the %i token becomes the capturing group (\d+)
        String expected = "test-2021-01-05\\.(\\d+)\\.log";

        assertEquals("Regex generated for a fixed date is not as expected", expected, regex);
    }
}
