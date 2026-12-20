package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: create a Logback context and a FileNamePattern that contains a literal,
        // an integer token (%i) and another literal. The pattern deliberately avoids
        // characters that have special meaning in regular‑expression syntax (e.g. '.')
        // so that the expected regex can be expressed unambiguously.
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%i_txt", context);

        // Act: obtain the regular‑expression representation of the pattern.
        String regex = fileNamePattern.toRegex();

        // Assert: the integer token should be replaced by the regex fragment "\d+",
        // while the literal parts are copied verbatim.
        assertEquals("log-\\d+_txt", regex);
    }
}
