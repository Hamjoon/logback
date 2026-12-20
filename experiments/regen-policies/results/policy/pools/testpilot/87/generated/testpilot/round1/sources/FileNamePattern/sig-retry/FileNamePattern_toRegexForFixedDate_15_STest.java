package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_STest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange: a simple pattern containing only a date token
        String pattern = "app-%d{yyyy-MM-dd}.log";
        Context context = new ContextBase();               // a minimal Context implementation
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Act: generate the regex for a fixed instant (2023‑01‑15)
        Instant instant = Instant.parse("2023-01-15T00:00:00Z");
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // Assert: the date token is replaced by the formatted date.
        // The implementation of toRegexForFixedDate does not escape the dot,
        // so we expect the literal string without an escaped dot.
        assertEquals("app-2023-01-15.log", regex);
    }
}
