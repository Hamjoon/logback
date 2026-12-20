package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SBTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a FileNamePattern with a literal, a date token and an integer token
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Fixed date: 2023-01-15
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // Act: generate the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert: literals stay unchanged, %d is replaced by the formatted date,
        // and %i is replaced by the integer‑matching group (\d+)
        assertEquals("log-2023-01-15.(\\d+).log", regex);
    }
}
