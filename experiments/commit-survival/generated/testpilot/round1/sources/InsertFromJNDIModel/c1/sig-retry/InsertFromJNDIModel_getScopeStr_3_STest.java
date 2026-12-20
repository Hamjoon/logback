package ch.qos.logback.core.model;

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
        model.setScopeStr(expectedScope);
        assertEquals("Scope string should match the value set via setScopeStr()", 
                     expectedScope, model.getScopeStr());

        // Change the scope again to ensure the getter reflects updates
        String anotherScope = "anotherScope";
        model.setScopeStr(anotherScope);
        assertEquals("Scope string should reflect the most recent setScopeStr() call", 
                     anotherScope, model.getScopeStr());
    }
}
