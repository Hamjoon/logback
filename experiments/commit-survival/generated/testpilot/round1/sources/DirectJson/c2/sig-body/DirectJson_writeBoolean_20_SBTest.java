package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() {
        // DirectJson needs a buffer; 20 bytes is more than enough for two booleans + separators.
        DirectJson json = new DirectJson(20);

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
