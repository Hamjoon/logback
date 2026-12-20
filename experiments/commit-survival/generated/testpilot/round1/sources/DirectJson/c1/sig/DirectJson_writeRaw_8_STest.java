package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeRaw_8_STest {

    @Test
    public void testWriteRaw() {
        DirectJson json = new DirectJson();

        // write a simple ASCII character
        json.writeRaw('a');
        assertEquals("a", json.toString());

        // write a character that would normally be escaped in JSON (double quote)
        json.writeRaw('"');
        assertEquals("a\"", json.toString());

        // write a non‑ASCII Unicode character
        json.writeRaw('\u2603'); // snowman
        assertEquals("a\"\u2603", json.toString());
    }
}
