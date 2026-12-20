package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code toRegexForFixedDate(Instant)} method of {@link FileNamePattern}.
 * The test verifies that the generated regular expression contains the correctly
 * formatted date for the supplied {@link Instant} and that it matches the expected
 * file name while rejecting other dates.
 *
 * <p>Note: {@link FileNamePattern#toRegexForFixedDate(Instant)} returns a regular
 * expression where the dot in the file extension is not escaped (i.e. it returns
 * {@code "app-2023-01-15.log"} rather than {@code "app-2023-01-15\\.log"}). The test
 * therefore expects the literal dot.</p>
 */
public class FileNamePattern_toRegexForFixedDate_15_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a mock Context (FileNamePattern only needs it for construction)
        Context mockContext = Mockito.mock(Context.class);

        // Pattern with a date token; the token uses the ISO‑like format yyyy-MM-dd
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Fixed instant to be used for the conversion
        Instant instant = Instant.parse("2023-01-15T10:20:30Z");

        // Act: obtain the regex for the fixed instant
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // The expected regex should have the date literal (dot left unescaped) and no
        // remaining date conversion tokens.
        String expectedRegex = "app-2023-01-15.log";

        // Assert: the generated regex matches the expectation
        assertEquals(
                "The generated regex does not match the expected literal date pattern",
                expectedRegex,
                regex);

        // Additionally, verify that the regex matches the correct file name
        assertTrue(
                "Regex should match the exact file name for the given instant",
                regex.matches("app-2023-01-15.log"));

        // And that it does NOT match a file name with a different date
        assertFalse(
                "Regex should not match a file name with a different date",
                regex.matches("app-2023-01-16.log"));
    }
}
