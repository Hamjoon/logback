package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Date;
import java.text.SimpleDateFormat;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class FileNamePattern_toRegexForFixedDate_14_SBTest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a mock Context (FileNamePattern only needs a non‑null context)
        Context mockContext = mock(Context.class);

        // Pattern containing a literal, a date token and an integer token
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Fixed date to be substituted for the %d token
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: obtain the regex for the fixed date
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // Assert: literals stay unchanged, %d is replaced by the formatted date,
        // and %i is replaced by the regex group (\d+)
        String expected = "log-2023-01-15.(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
