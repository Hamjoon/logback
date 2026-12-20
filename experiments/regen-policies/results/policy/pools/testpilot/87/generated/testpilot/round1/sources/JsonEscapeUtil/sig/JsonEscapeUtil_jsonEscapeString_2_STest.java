package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_STest {

    @Test
    public void testJsonEscapeString() {
        // String containing all characters that must be escaped in JSON
        String input = "Quote: \" Backslash: \\ Newline:\n Tab:\t Carriage\r FormFeed\f Backspace\b Control\u0001";
        String expected = "Quote: \\\" Backslash: \\\\ Newline:\\n Tab:\\t Carriage\\r FormFeed\\f Backspace\\b Control\\u0001";

        // Verify proper escaping
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));

        // Verify that a null input returns null (as per typical implementation)
        assertNull(JsonEscapeUtil.jsonEscapeString(null));

        // Verify that a string without characters needing escaping is returned unchanged
        String plain = "simple text 123";
        assertEquals(plain, JsonEscapeUtil.jsonEscapeString(plain));
    }
}
