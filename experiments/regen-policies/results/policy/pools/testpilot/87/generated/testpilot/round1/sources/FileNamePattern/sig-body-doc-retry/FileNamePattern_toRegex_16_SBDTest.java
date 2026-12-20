package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBDTest {

    @Test
    public void testToRegex() {
        // Arrange: a pattern containing a literal, a date token and an integer token
        String patternStr = "test-%d{yyyy}.%i.log";
        Context ctx = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, ctx);
        // No explicit start() call is required – the constructor with Context
        // performs the necessary initialisation.

        // Act
        String regex = fileNamePattern.toRegex();

        // Assert: literals are kept as‑is, %d{yyyy} becomes \d{4}, %i becomes \d+
        // Note: literal '.' characters are not escaped by toRegex()
        String expected = "test-\\d{4}.\\d+.log";
        assertEquals("The generated regex does not match the expected value.", expected, regex);
    }
}
