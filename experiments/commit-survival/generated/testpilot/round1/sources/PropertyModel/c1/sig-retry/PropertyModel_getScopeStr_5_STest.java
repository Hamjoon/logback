package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getScopeStr_5_STest {

    @Test
    public void testGetScopeStr() {
        // Create a fresh PropertyModel – by default the scope should be unset (null)
        PropertyModel model = new PropertyModel();
        assertNull("Scope string should be null when not set", model.getScopeStr());

        // Set a known scope value using the public setter for the scope string.
        // The enum values in Logback are typically "local", "context", and "system".
        // "context" is a safe choice for the test.
        model.setScopeStr("context");
        assertEquals("Scope string should reflect the value set via setScopeStr",
                     "context", model.getScopeStr());

        // Change the scope to another valid value and verify the getter updates accordingly
        model.setScopeStr("system");
        assertEquals("Scope string should update when the scope is changed",
                     "system", model.getScopeStr());
    }
}
