package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.time.Instant;
import java.util.TimeZone;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Force a known time‑zone so that the date part of the pattern is deterministic.
        TimeZone originalTz = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A mock Context is sufficient – FileNamePattern does not require any
            // specific behaviour from the Context for this test.
            Context context = Mockito.mock(Context.class);

            // Pattern contains a date token (%d) and an index token (%i).
            // The date token will be replaced by the formatted instant,
            // the index token will be turned into a regex group that matches one or more digits.
            FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

            // An arbitrary instant; with UTC the formatted date will be 2023-08-15.
            Instant instant = Instant.parse("2023-08-15T10:20:30Z");

            // Invoke the method under test.
            String regex = fileNamePattern.toRegexForFixedDate(instant);

            // Expected regex:
            //   - the literal parts are not escaped by the current implementation,
            //     so the dot characters appear as literal '.' in the string.
            //   - the date token is replaced by the concrete date string
            //   - the %i token becomes a capturing group for digits: (\d+)
            String expected = "log-2023-08-15.(\\d+).log";

            assertEquals("The generated regex does not match the expected pattern.", expected, regex);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTz);
        }
    }
}
