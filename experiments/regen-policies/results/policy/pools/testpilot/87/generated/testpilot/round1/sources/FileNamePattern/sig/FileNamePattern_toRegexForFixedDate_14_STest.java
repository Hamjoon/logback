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
public class FileNamePattern_toRegexForFixedDate_14_STest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a context and a FileNamePattern that contains a date token.
        Context context = new ContextBase();
        String patternStr = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, context);

        // Use a fixed date: 2023‑01‑15
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: obtain the regex that should match the concrete file name for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // The expected regex is the literal file name with regex‑meta characters escaped.
        String expectedRegex = "log-2023-01-15\\.txt";

        // Assert: the generated regex matches the expectation.
        assertEquals("Regex for fixed date does not match expected value", expectedRegex, regex);

        // Additionally, verify that the regex actually matches the concrete file name.
        String concreteFileName = "log-2023-01-15.txt";
        assertTrue("Generated regex should match the concrete file name",
                concreteFileName.matches(regex));
    }
}
