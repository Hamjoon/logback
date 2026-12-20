package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() {
        // Create a fresh model – the scope should be unset (null)
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Scope string should be null before it is set", model.getScopeStr());

        // Set a specific scope and verify that the getter returns the same value
        String expectedScope = "myCustomScope";
        model.setScope(expectedScope);
        assertEquals("Scope string should match the value set via setScope()", 
                     expectedScope, model.getScopeStr());

        // Change the scope again to ensure the getter reflects updates
        String anotherScope = "anotherScope";
        model.setScope(anotherScope);
        assertEquals("Scope string should reflect the most recent setScope() call", 
                     anotherScope, model.getScopeStr());
    }
}
