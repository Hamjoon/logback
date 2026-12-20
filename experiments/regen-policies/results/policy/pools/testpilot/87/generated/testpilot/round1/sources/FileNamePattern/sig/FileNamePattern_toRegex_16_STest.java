package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.regex.Pattern;

/**
 * Tests for {@link FileNamePattern#toRegex()}.
 */
public class FileNamePattern_toRegex_16_STest {

    @Test
    public void testToRegex() {
        // Arrange: a typical rolling file name pattern with a date and an index token
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act: obtain the generated regular expression
        String regex = fileNamePattern.toRegex();

        // Assert: the regex is not null/empty
        assertNotNull("Regex should not be null", regex);
        assertFalse("Regex should not be empty", regex.isEmpty());

        // Compile the regex and verify it matches a correctly‑formatted file name
        Pattern pattern = Pattern.compile(regex);
        assertTrue("Should match a valid file name",
                pattern.matcher("log-2023-08-15.3.log").matches());

        // Verify that malformed file names do NOT match
        assertFalse("Should reject missing dashes in the date",
                pattern.matcher("log-20230815.3.log").matches());
        assertFalse("Should reject missing index token",
                pattern.matcher("log-2023-08-15.log").matches());
        assertFalse("Should reject completely unrelated name",
                pattern.matcher("random.txt").matches());

        // The generated regex should contain an escaped dot before the extension
        assertThat("Regex should escape the dot before the extension",
                regex, Matchers.containsString("\\.log"));
    }
}
