package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SBDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a context and a FileNamePattern that contains both a date token (%d) and an integer token (%i)
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed, known date: 2021‑12‑31
        Calendar cal = new GregorianCalendar(2021, Calendar.DECEMBER, 31);
        Date fixedDate = cal.getTime();

        // Act: obtain the regex for the fixed date
        String actualRegex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert: the date part should be rendered as the literal date string,
        // and the integer token should be replaced by the capturing group (\d+)
        String expectedRegex = "log-2021-12-31.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expectedRegex, actualRegex);
    }
}
