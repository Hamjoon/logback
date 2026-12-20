package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_STest {

    @Test
    public void testWriteBoolean() {
        // Test true
        DirectJson djTrue = new DirectJson();
        djTrue.writeBoolean(true);
        assertEquals("true", djTrue.toString());

        // Test false
        DirectJson djFalse = new DirectJson();
        djFalse.writeBoolean(false);
        assertEquals("false", djFalse.toString());

        // Test consecutive writes to ensure proper appending without separators
        DirectJson djBoth = new DirectJson();
        djBoth.writeBoolean(true);
        djBoth.writeBoolean(false);
        assertEquals("truefalse", djBoth.toString());
    }
}
