package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_STest {

    @Test
    public void testWriteBoolean() {
        // Test true value
        DirectJson jsonTrue = new DirectJson();
        jsonTrue.writeBoolean(true);
        // DirectJson does not override Object#toString in this version,
        // so we need to obtain the underlying buffer content.
        String trueResult = jsonTrue.getBuffer().toString();
        assertEquals("true", trueResult);

        // Test false value
        DirectJson jsonFalse = new DirectJson();
        jsonFalse.writeBoolean(false);
        String falseResult = jsonFalse.getBuffer().toString();
        assertEquals("false", falseResult);
    }
}
