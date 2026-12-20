package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() {
        // Verify the default value when no scope has been set
        DefineModel model = new DefineModel();
        assertNull("Scope string should be null before it is set", model.getScopeStr());

        // Set a known scope and verify the getter returns the same string
        model.setScope("local");
        assertEquals("local", model.getScopeStr());

        // Change the scope to another valid value and verify again
        model.setScope("system");
        assertEquals("system", model.getScopeStr());
    }
}
