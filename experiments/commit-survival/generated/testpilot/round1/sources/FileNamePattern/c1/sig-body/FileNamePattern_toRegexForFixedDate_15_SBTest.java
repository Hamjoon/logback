package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SBTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: create a FileNamePattern that contains a literal, a date token and an integer token
        Context context = new ContextBase();
        String pattern = "test-%d{yyyy-MM-dd}-%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a fixed instant: 2023‑01‑15T00:00:00Z
        Instant fixedInstant = Instant.parse("2023-01-15T00:00:00Z");

        // Act: obtain the regex that should match a file name for the given instant
        String regex = fileNamePattern.toRegexForFixedDate(fixedInstant);

        // Assert: the literal parts are kept, the date token is replaced by the formatted date,
        // and the integer token is replaced by the capturing group (\d+)
        String expected = "test-2023-01-15-(\\d+).log";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
