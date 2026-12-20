package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Verify that the default value (when nothing is set) is null.
        assertNull("Default scope should be null", model.getScopeStr());

        // Set a non‑empty scope and verify the getter returns the same value.
        model.setScope("myScope");
        assertEquals("myScope", model.getScopeStr());

        // Set an empty string and verify it is returned unchanged.
        model.setScope("");
        assertEquals("", model.getScopeStr());

        // Set null explicitly and verify the getter returns null.
        model.setScope(null);
        assertNull(model.getScopeStr());
    }
}
