package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_14_STest {

    @Test
    public void testToRegexForFixedDate() throws ParseException {
        // pattern contains a date conversion (%d) and an integer conversion (%i)
        String patternStr = "log-%d{yyyy-MM-dd}.%i.log.gz";
        FileNamePattern fnp = new FileNamePattern(patternStr, (Context) null);

        // fixed date to be injected into the pattern
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // obtain the regex that should match files generated on the fixed date
        String regex = fnp.toRegexForFixedDate(fixedDate);

        // Expected regex:
        //   - the literal parts are escaped ('.' -> '\.')
        //   - the date part is replaced by the formatted date string
        //   - the %i token becomes '(\d+)' (a capturing group for one or more digits)
        String expected = "log-2023-01-15\\.(\\d+)\\.log\\.gz";

        assertEquals("The generated regex does not match the expected value", expected, regex);

        // Verify that the regex actually matches a realistic file name for that date
        String matchingFileName = "log-2023-01-15.42.log.gz";
        assertTrue("The regex should match a file name with the fixed date and an index",
                matchingFileName.matches(regex));

        // And it should NOT match a file name with a different date
        String nonMatchingFileName = "log-2023-01-16.1.log.gz";
        assertFalse("The regex must not match a file name with a different date",
                nonMatchingFileName.matches(regex));
    }
}
