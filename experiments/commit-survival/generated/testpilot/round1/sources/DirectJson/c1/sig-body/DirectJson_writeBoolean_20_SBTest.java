package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() {
        // Test true value
        DirectJson jsonTrue = new DirectJson();
        jsonTrue.writeBoolean(true);
        assertEquals("true:", jsonTrue.toString());

        // Test false value
        DirectJson jsonFalse = new DirectJson();
        jsonFalse.writeBoolean(false);
        assertEquals("false:", jsonFalse.toString());
    }
}
