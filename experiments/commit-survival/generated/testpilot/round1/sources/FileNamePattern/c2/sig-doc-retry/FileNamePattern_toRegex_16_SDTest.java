package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.regex.Pattern;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_SDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a mock Context (FileNamePattern only needs a non‑null Context)
        Context mockContext = Mockito.mock(Context.class);

        // The pattern contains a date token (%d) and an index token (%i)
        String patternStr = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, mockContext);

        // Act: obtain the generated regular expression
        String regex = fileNamePattern.toRegex();

        // Compile the regex to ensure it is syntactically valid
        Pattern compiled = Pattern.compile(regex);

        // Assert: the regex should match a correctly formatted file name
        assertTrue("Regex should match a valid file name",
                compiled.matcher("log-2023-08-15.3.log").matches());

        // Assert: it should NOT match an incorrectly formatted date (single‑digit month)
        assertFalse("Regex should reject an invalid month format",
                compiled.matcher("log-2023-8-15.3.log").matches());

        // Assert: it should NOT match a file name missing the index part
        assertFalse("Regex should reject a file name without the index",
                compiled.matcher("log-2023-08-15.log").matches());

        // Additional sanity check: the generated regex contains a literal dot between the
        // date and the index (Logback does not escape this dot, so we just verify its presence)
        assertThat("Generated regex should contain a literal dot between date and index",
                regex, containsString("."));

        // Verify that the regex contains a digit pattern for the date (e.g., \\d{4}-\\d{2}-\\d{2})
        assertThat("Generated regex should contain a date digit pattern",
                regex, matchesPattern(".*\\\\d\\{4\\}.*\\\\d\\{2\\}.*\\\\d\\{2\\}.*"));
    }
}
