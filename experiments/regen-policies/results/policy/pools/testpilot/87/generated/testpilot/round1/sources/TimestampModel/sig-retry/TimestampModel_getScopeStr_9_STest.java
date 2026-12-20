package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() {
        TimestampModel model = new TimestampModel();

        // By default the scope string should be null
        assertNull("Default scope should be null", model.getScopeStr());

        // Set to "relative" using the public setter and verify
        model.setScopeStr("relative");
        assertEquals("relative", model.getScopeStr());

        // Change to "absolute" using the public setter and verify again
        model.setScopeStr("absolute");
        assertEquals("absolute", model.getScopeStr());
    }
}
