package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_SBTest {

    @Test
    public void testJsonEscapeString() {
        // Simple characters should pass through unchanged
        assertEquals("abc", JsonEscapeUtil.jsonEscapeString("abc"));
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));

        // Characters that require JSON escaping must be transformed correctly
        String input = "Quote: \" Backslash: \\ Newline:\n Tab:\t Carriage:\r Backspace:\b FormFeed:\f";

        // Expected JSON‑escaped representation of the input string.
        //   - Double quote  -> \"
        //   - Backslash     -> \\
        //   - Newline       -> \n
        //   - Tab           -> \t
        //   - Carriage return -> \r
        //   - Backspace     -> \b
        //   - Form feed     -> \f
        String expected = "Quote: \\\" Backslash: \\\\ Newline:\\n Tab:\\t Carriage:\\r Backspace:\\b FormFeed:\\f";

        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }
}
