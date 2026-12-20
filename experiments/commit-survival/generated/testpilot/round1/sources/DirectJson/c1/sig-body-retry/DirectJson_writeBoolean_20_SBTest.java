package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() {
        // Test true value
        DirectJson jsonTrue = new DirectJson();
        jsonTrue.writeBoolean(true);
        // DirectJson does not override Object#toString, so we need to read the
        // underlying buffer that holds the generated JSON.
        assertEquals("true:", jsonTrue.getStringBuilder().toString());

        // Test false value
        DirectJson jsonFalse = new DirectJson();
        jsonFalse.writeBoolean(false);
        assertEquals("false:", jsonFalse.getStringBuilder().toString());
    }
}
