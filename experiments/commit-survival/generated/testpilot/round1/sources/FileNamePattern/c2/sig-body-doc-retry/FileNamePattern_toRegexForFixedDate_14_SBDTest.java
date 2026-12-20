package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests the {@code toRegexForFixedDate(Date)} method of {@link FileNamePattern}.
 */
public class FileNamePattern_toRegexForFixedDate_14_SBDTest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a mock Context and a FileNamePattern containing both %d and %i tokens
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.%i.log", mockContext);
        // No need to call start() – the constructor already prepares the pattern.

        // Known date to be fixed in the regex
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: obtain the regex for the fixed date
        String actualRegex = pattern.toRegexForFixedDate(fixedDate);

        // Assert: the date part is replaced by the formatted date and the %i token becomes (\d+)
        String expectedRegex = "test-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expectedRegex, actualRegex);
    }
}
