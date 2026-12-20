package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a context and a FileNamePattern that contains a literal,
        // a date token (%d{yyyy-MM-dd}) and an integer token (%i)
        Context context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act: obtain the regular‑expression representation
        String regex = pattern.toRegex();

        // Assert: the regex should reflect the literal parts, the date pattern and the integer token
        // Expected: log-\d{4}-\d{2}-\d{2}[.\d+].log
        // (Logback's FileNamePattern builds a character class for the dot and the integer token)
        String expected = "log-\\d{4}-\\d{2}-\\d{2}[.\\d+].log";
        assertEquals("The generated regex does not match the expected pattern", expected, regex);
    }
}
