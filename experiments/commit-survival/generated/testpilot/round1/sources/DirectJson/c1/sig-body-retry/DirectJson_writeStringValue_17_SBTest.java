package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() {
        // simple key/value
        DirectJson dj1 = new DirectJson();
        dj1.writeStringValue("name", "John");
        // DirectJson does not override Object#toString, use the provided accessor
        assertEquals("\"name\":\"John\"", dj1.getJsonString());

        // key/value containing characters that need JSON escaping
        DirectJson dj2 = new DirectJson();
        dj2.writeStringValue("quote", "\"test\"\n\r\\");
        // Expected JSON string: "quote":"\"test\"\n\r\\"
        // In JSON the double‑quote, backslash, newline and carriage‑return are escaped.
        String expected = "\"quote\":\"\\\"test\\\"\\n\\r\\\\\"";
        assertEquals(expected, dj2.getJsonString());
    }
}
