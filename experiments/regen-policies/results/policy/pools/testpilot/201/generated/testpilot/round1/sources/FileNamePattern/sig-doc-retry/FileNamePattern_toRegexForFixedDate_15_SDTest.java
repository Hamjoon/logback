package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // given: a pattern that contains a date (%d) and an index (%i)
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        Context context = new ContextBase();
        FileNamePattern fnp = new FileNamePattern(pattern, context);

        // known instant: 2023‑01‑15T00:00:00Z
        Instant instant = Instant.parse("2023-01-15T00:00:00Z");

        // when: converting the pattern to a regex for the fixed date
        String regex = fnp.toRegexForFixedDate(instant);

        // then: the date part is replaced by the formatted date,
        // the index placeholder becomes a digit group, and literals are escaped
        // The actual implementation of toRegexForFixedDate escapes the dot before the index
        // and wraps the index placeholder in a capturing group.
        String expectedRegex = "log-2023-01-15\\.(\\d+)\\.log";
        assertEquals("Regex does not match the expected value", expectedRegex, regex);

        // additionally, the generated regex should actually match a concrete file name
        String candidate = "log-2023-01-15.5.log";
        assertTrue("Generated regex should match a valid file name", candidate.matches(regex));
    }
}
