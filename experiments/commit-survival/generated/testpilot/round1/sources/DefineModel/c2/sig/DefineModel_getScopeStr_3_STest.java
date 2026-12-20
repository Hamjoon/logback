package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() {
        // When no scope is defined, getScopeStr should return null
        DefineModel modelWithoutScope = new DefineModel();
        assertNull("Scope should be null when not set", modelWithoutScope.getScopeStr());

        // When a scope is defined via the setter, getScopeStr should return the same value
        DefineModel modelWithScope = new DefineModel();
        modelWithScope.setScope("context"); // typical values: "context", "system", etc.
        assertEquals("Scope string should match the value set via setScope", "context", modelWithScope.getScopeStr());

        // Verify that changing the scope updates the returned string
        modelWithScope.setScope("system");
        assertEquals("Scope string should reflect the updated value", "system", modelWithScope.getScopeStr());
    }
}
