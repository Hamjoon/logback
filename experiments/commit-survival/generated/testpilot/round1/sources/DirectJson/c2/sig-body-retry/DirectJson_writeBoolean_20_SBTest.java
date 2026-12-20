package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() {
        // DirectJson provides a no‑arg constructor that creates an internal buffer
        // large enough for typical usage. The default size is sufficient for the
        // two boolean literals and the separators used in this test.
        DirectJson json = new DirectJson();

        // Write a true value followed by a false value.
        json.writeBoolean(true);
        json.writeBoolean(false);

        // The implementation appends the KV separator (':') after each value.
        // Expected output: "true:false:"
        String expected = "true:false:";
        assertEquals("The JSON buffer should contain the correct boolean literals followed by the KV separator",
                     expected, json.toString());
    }
}
