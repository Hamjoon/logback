package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange – create a FileNamePattern that contains a date and an integer token
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);

        // Fixed date: 2021‑03‑15
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // Act – obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert – the regex should be exactly as expected (the implementation does not add ^ and $)
        String expectedRegex = "log-2021-03-15\\.(\\d+)\\.txt";
        assertEquals("Generated regex does not match the expected pattern", expectedRegex, regex);

        // The regex must match a file name that uses the same date and any integer index
        assertTrue("Regex should match a valid file name",
                Pattern.matches(regex, "log-2021-03-15.3.txt"));

        // The regex must NOT match a file name with a different date
        assertFalse("Regex should not match a file name with a different date",
                Pattern.matches(regex, "log-2021-03-16.3.txt"));
    }
}
