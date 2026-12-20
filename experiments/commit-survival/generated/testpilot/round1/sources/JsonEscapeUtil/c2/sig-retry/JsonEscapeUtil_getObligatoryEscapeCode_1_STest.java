package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_STest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Mapping of characters that must be escaped to their expected JSON escape sequences
        char[] chars = {
                '"', '\\', '\b', '\f', '\n', '\r', '\t'
        };
        // NOTE: In a Java string literal a single backslash is written as "\\".
        // The JSON escape for a backslash is "\" (i.e. a single backslash character),
        // therefore the expected Java string is "\\".
        String[] expectedEscapes = {
                "\\\"",   // quote -> \"
                "\\",     // backslash -> \
                "\\b",    // backspace -> \b
                "\\f",    // formfeed -> \f
                "\\n",    // newline -> \n
                "\\r",    // carriage return -> \r
                "\\t"     // tab -> \t
        };

        // Verify each obligatory character returns the correct escape code
        for (int i = 0; i < chars.length; i++) {
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(chars[i]);
            assertEquals("Escape code for character " + (int) chars[i],
                    expectedEscapes[i], actual);
        }

        // Verify a character that does not require escaping returns null
        assertNull("Non‑obligatory character should return null",
                JsonEscapeUtil.getObligatoryEscapeCode('a'));
        assertNull("Non‑obligatory character should return null",
                JsonEscapeUtil.getObligatoryEscapeCode('1'));
        assertNull("Non‑obligatory character should return null",
                JsonEscapeUtil.getObligatoryEscapeCode(' '));
    }
}
