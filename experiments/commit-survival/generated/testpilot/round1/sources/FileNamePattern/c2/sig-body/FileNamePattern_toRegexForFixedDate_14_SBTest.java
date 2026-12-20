package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests the {@code toRegexForFixedDate(Date)} method of {@link FileNamePattern}.
 */
public class FileNamePattern_toRegexForFixedDate_14_SBTest {

    @Test
    public void testToRegexForFixedDate() throws ParseException {
        // Arrange: a pattern containing a literal, a date token and an integer token
        String pattern = "log-%d{yyyy-MM-dd}.%i.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern);
        // Provide a mock Context (required for internal initialisation) and start the pattern
        Context mockContext = Mockito.mock(Context.class);
        fileNamePattern.setContext(mockContext);
        fileNamePattern.start();

        // Fixed date to be injected into the pattern
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: obtain the regex for the fixed date
        String actualRegex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert: literals are kept, the date token is replaced by the formatted date,
        // and the integer token is replaced by the regex group "(\\d+)".
        String expectedRegex = "log-2023-01-15.(\\d+).txt";
        assertEquals("The generated regex does not match the expected value.", expectedRegex, actualRegex);
    }
}
