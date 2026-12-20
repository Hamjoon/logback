package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_STest {

    @Test
    public void testJsonEscapeString() {
        // Normal characters should remain unchanged
        assertEquals("abc", JsonEscapeUtil.jsonEscapeString("abc"));

        // Empty string should stay empty
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));

        // Null input should throw NullPointerException (as the implementation does not accept null)
        assertThrows(NullPointerException.class, () -> JsonEscapeUtil.jsonEscapeString(null));

        // String containing all JSON‑special characters
        String input = "Quote:\" Backslash:\\ Newline:\n Tab:\t CarriageReturn:\r FormFeed:\f Backspace:\b Control:\u0001 End";
        String expected = "Quote:\\\" Backslash:\\\\ Newline:\\n Tab:\\t CarriageReturn:\\r FormFeed:\\f Backspace:\\b Control:\\u0001 End";

        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }
}
