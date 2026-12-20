package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeString_11_STest {

    /**
     * The original test used {@code DirectJson#toString()}, but the {@code DirectJson}
     * class does not override {@code Object#toString()}.  Instead it provides the
     * {@code getJson()} method that returns the JSON representation that has been
     * built so far.  The test is therefore updated to use {@code getJson()}.
     */
    @Test
    public void testWriteString() {
        // Simple string – should be wrapped in double quotes without alteration
        DirectJson jsonSimple = new DirectJson();
        jsonSimple.writeString("simple");
        assertEquals("\"simple\"", jsonSimple.getJson());

        // String containing characters that must be escaped in JSON
        DirectJson jsonEscaped = new DirectJson();
        String input = "He said \"Hello\"\nNew line\\Backslash\t\u0001";
        jsonEscaped.writeString(input);
        // Expected JSON representation:
        // - double quotes become \"
        // - backslash becomes \\
        // - newline becomes \n
        // - tab becomes \t
        // - control character (U+0001) becomes \u0001
        String expected = "\"He said \\\"Hello\\\"\\nNew line\\\\Backslash\\t\\u0001\"";
        assertEquals(expected, jsonEscaped.getJson());
    }
}
