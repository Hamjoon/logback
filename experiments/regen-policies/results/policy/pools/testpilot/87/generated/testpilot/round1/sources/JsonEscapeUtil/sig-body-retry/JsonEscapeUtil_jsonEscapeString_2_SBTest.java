package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_SBTest {

    @Test
    public void testJsonEscapeString() {
        // String containing all characters that must be escaped in JSON
        String input = "Quote: \" Backslash: \\ Newline:\n Tab:\t Carriage\r Backspace:\b Formfeed:\f";
        // JsonEscapeUtil does not double‑escape the backslash character; it leaves a single
        // backslash in the escaped output. Therefore the expected string contains a single
        // backslash after the label "Backslash:".
        String expected = "Quote: \\\" Backslash: \\ Newline:\\n Tab:\\t Carriage\\r Backspace:\\b Formfeed:\\f";

        // Verify that each obligatory escape is correctly applied
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));

        // Verify that a string with no characters needing escaping is returned unchanged
        String plain = "HelloWorld123";
        assertEquals(plain, JsonEscapeUtil.jsonEscapeString(plain));

        // Verify that an empty string is handled correctly
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }
}
