package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getScopeStr_5_STest {

    @Test
    public void testGetScopeStr() {
        // A newly created PropertyModel should have no scope defined.
        PropertyModel model = new PropertyModel();
        assertNull("Scope should be null when not set", model.getScopeStr());

        // Setting a non‑null scope should be reflected by getScopeStr().
        model.setScope("context");
        assertEquals("Scope string should match the value set", "context", model.getScopeStr());

        // Resetting the scope to null should again return null.
        model.setScope(null);
        assertNull("Scope should be null after being reset to null", model.getScopeStr());
    }
}
