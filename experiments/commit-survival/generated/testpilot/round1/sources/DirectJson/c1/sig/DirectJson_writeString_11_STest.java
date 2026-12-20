package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeString_11_STest {

    @Test
    public void testWriteString() {
        // Prepare a string containing characters that must be escaped in JSON
        String input = "He said, \"Hello\\World\"\nNew line\tTab\bBackspace\rCarriage\fFormfeed\u0001CtrlA";
        // Expected JSON representation (quotes are part of the JSON string literal)
        String expected = "\"He said, \\\"Hello\\\\World\\\"\\nNew line\\tTab\\bBackspace\\rCarriage\\fFormfeed\\u0001CtrlA\"";

        DirectJson dj = new DirectJson();
        dj.writeString(input);
        String actual = dj.toString();

        assertEquals("The JSON string should be correctly escaped and quoted", expected, actual);
    }
}
