package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_STest {

    /**
     * Helper that extracts the JSON text from a {@link DirectJson} instance.
     * {@code DirectJson} does not override {@code Object#toString()}, so we
     * need to read the underlying {@link StringBuilder} buffer.
     */
    private static String jsonText(DirectJson json) {
        // DirectJson provides access to its internal buffer via getBuffer()
        return json.getBuffer().toString();
    }

    @Test
    public void testWriteBoolean() {
        // Test true value
        DirectJson jsonTrue = new DirectJson();
        jsonTrue.writeBoolean(true);
        assertEquals("true", jsonText(jsonTrue));

        // Test false value
        DirectJson jsonFalse = new DirectJson();
        jsonFalse.writeBoolean(false);
        assertEquals("false", jsonText(jsonFalse));

        // Ensure successive calls concatenate correctly
        DirectJson jsonBoth = new DirectJson();
        jsonBoth.writeBoolean(true);
        jsonBoth.writeBoolean(false);
        assertEquals("truefalse", jsonText(jsonBoth));
    }
}
