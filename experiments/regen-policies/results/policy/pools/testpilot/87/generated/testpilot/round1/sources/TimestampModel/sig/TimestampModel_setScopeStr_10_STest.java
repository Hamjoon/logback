package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setScopeStr_10_STest {

    @Test
    public void testSetScopeStr() {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act & Assert: set a non‑null scope string and verify it is stored correctly
        String scope = "myScope";
        model.setScopeStr(scope);
        assertEquals("The scope string should be set to the value provided", scope, model.getScopeStr());

        // Act & Assert: set a null scope string and verify the getter returns null
        model.setScopeStr(null);
        assertNull("The scope string should be null after setting null", model.getScopeStr());
    }
}
