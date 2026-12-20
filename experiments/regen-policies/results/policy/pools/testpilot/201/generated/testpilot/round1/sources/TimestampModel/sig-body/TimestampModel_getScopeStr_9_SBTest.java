package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getScopeStr_9_SBTest {

    @Test
    public void testGetScopeStr() {
        // Verify default value is null
        TimestampModel defaultModel = new TimestampModel();
        assertNull("Default scopeStr should be null", defaultModel.getScopeStr());

        // Set a specific scope string and verify the getter returns it
        TimestampModel model = new TimestampModel();
        String expectedScope = "myCustomScope";
        model.setScopeStr(expectedScope);
        assertEquals("Getter should return the value set via setter", expectedScope, model.getScopeStr());
    }
}
