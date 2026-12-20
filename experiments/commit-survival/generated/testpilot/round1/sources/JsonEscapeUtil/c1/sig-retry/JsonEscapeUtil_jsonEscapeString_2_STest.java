package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_STest {

    @Test
    public void testJsonEscapeStringNormal() {
        // Normal characters should remain unchanged
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));

        // String containing all JSON‑special characters and a few Unicode characters
        String input = "Quote:\" Backslash:\\ Newline:\n Tab:\t Carriage\r Return\b Backspace\f FormFeed\u0001 Unicode\u00A9";
        String expected = "Quote:\\\" Backslash:\\\\ Newline:\\n Tab:\\t Carriage\\r Return\\b Backspace\\f FormFeed\\u0001 Unicode\\u00a9";

        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test(expected = NullPointerException.class)
    public void testJsonEscapeStringNull() {
        // The implementation does not accept null, so we expect a NPE
        JsonEscapeUtil.jsonEscapeString(null);
    }
}
