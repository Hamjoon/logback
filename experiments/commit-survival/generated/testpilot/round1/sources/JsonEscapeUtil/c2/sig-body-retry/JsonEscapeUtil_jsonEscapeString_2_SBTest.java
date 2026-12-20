package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_SBTest {

    @Test
    public void testJsonEscapeString() {
        // Input containing characters that must be escaped in JSON.
        // Note: Logback's JsonEscapeUtil also escapes the forward slash '/' as "\/".
        String input = "a\"b/c\n\r\t\b\f\u0001";

        // Expected JSON‑escaped representation:
        //  - double quote  -> \"
        //  - forward slash -> \/
        //  - newline       -> \n
        //  - carriage return -> \r
        //  - tab           -> \t
        //  - backspace     -> \b
        //  - formfeed      -> \f
        //  - control char U+0001 -> \u0001
        String expected = "a\\\"b\\/c\\n\\r\\t\\b\\f\\u0001";

        String actual = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("JSON escaping did not produce the expected result", expected, actual);
    }
}
