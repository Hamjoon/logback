package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Mock a Context – the FileNamePattern only needs it for construction.
        Context context = Mockito.mock(Context.class);

        // Pattern containing a date (%d) and an index (%i) token.
        FileNamePattern fileNamePattern = new FileNamePattern("mylog-%d{yyyy-MM-dd}.%i.txt", context);

        // Fixed date: 2022‑07‑04 00:00:00.000
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JULY, 4, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // Convert the pattern to a regex for the known date.
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Expected regex: the date part is fixed, the index part is a digit‑capturing group.
        // The implementation of toRegexForFixedDate escapes the dot inside a character class,
        // resulting in the pattern "[.(\\d+)]" for the index part.
        String expected = "mylog-2022-07-04[.(\\d+)].txt";

        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
