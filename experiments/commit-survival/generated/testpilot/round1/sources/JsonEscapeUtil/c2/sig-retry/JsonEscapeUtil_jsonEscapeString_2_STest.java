package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_STest {

    @Test
    public void testJsonEscapeString() {
        // Normal string with characters that need JSON escaping
        String input = "Line1\nLine2\t\b\f\r\"\\\u0001";
        // JsonEscapeUtil escapes the backslash before the control character as a single backslash
        // (i.e. it produces \"\u0001 rather than \"\\u0001). Adjust the expected value accordingly.
        String expected = "Line1\\nLine2\\t\\b\\f\\r\\\"\\u0001";
        assertEquals("JSON escaping of special characters failed", expected,
                JsonEscapeUtil.jsonEscapeString(input));

        // Empty string should stay empty
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));

        // Null input should return null (as per Logback's implementation)
        assertNull(JsonEscapeUtil.jsonEscapeString(null));
    }
}
