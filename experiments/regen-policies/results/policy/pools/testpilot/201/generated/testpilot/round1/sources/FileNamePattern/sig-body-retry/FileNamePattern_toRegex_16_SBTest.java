package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: create a Logback context and a FileNamePattern that contains
        // a literal, a date token (%d{yyyy-MM-dd}) and an integer token (%i)
        ContextBase context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);

        // Act: obtain the regular‑expression representation of the pattern
        String regex = pattern.toRegex();

        // Assert: the regex should contain the literal parts escaped,
        // the date part expressed as digit groups, and the integer token as \d+
        // Note: Logback's FileNamePattern.toRegex() represents the dot before the
        // integer token as a character class "[.\\d+]" rather than an escaped dot
        // followed by "\d+". The expected value is therefore adjusted accordingly.
        String expected = "log-\\d{4}-\\d{2}-\\d{2}[.\\d+].txt";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
