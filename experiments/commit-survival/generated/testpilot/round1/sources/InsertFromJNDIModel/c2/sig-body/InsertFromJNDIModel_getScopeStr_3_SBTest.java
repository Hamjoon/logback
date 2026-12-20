package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() {
        // Create a fresh instance – the default scope should be null
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Default scopeStr should be null", model.getScopeStr());

        // Set a specific scope string and verify the getter returns it
        String expectedScope = "application";
        model.setScopeStr(expectedScope);
        assertEquals("Getter should return the value set via setter", expectedScope, model.getScopeStr());

        // Change the scope again to ensure the getter reflects updates
        String anotherScope = "session";
        model.setScopeStr(anotherScope);
        assertEquals("Getter should reflect the most recent value", anotherScope, model.getScopeStr());
    }
}
