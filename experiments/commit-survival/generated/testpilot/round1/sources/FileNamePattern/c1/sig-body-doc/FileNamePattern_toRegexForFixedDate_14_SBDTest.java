package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.util.Date)}.
 */
public class FileNamePattern_toRegexForFixedDate_14_SBDTest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a pattern that contains a date token and an integer token
        Context context = new ContextBase();
        String pattern = "test-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Known date to be fixed in the regex
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: generate the regex for the fixed date
        String actualRegex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert: literals are kept, the date token is replaced by the formatted date,
        // and the integer token is replaced by the capturing group (\d+)
        String expectedRegex = "test-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expectedRegex, actualRegex);
    }
}
