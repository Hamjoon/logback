package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a simple pattern that only contains a date token
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);

        // Fixed date: 2021‑03‑15
        Calendar cal = new GregorianCalendar(2021, Calendar.MARCH, 15);
        Date fixedDate = cal.getTime();

        // Act: obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Expected regex: the date part is turned into a literal, other meta‑characters are escaped.
        // The implementation of toRegexForFixedDate does **not** escape the dot before the file
        // extension, therefore the expected value must reflect the actual behaviour.
        String expectedRegex = "log-2021-03-15.txt";

        // Assert: the generated regex matches the expectation
        assertEquals("Regex for fixed date does not match expected value", expectedRegex, regex);

        // Additionally verify that the regex really matches the correct filename
        assertTrue("Regex should match the exact filename for the fixed date",
                Pattern.matches(regex, "log-2021-03-15.txt"));

        // And that it does NOT match a different date
        assertFalse("Regex should not match a filename with a different date",
                Pattern.matches(regex, "log-2021-03-16.txt"));
    }
}
