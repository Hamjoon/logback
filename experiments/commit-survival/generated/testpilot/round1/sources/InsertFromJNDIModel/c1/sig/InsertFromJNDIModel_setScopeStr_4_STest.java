package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() {
        // Arrange: create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act & Assert: set a normal non‑null value and verify it is stored correctly
        String scopeValue = "java:comp/env";
        model.setScopeStr(scopeValue);
        assertEquals("The scope string should be stored unchanged", scopeValue, model.getScopeStr());

        // Act & Assert: set an empty string and verify it is stored as‑is
        String emptyScope = "";
        model.setScopeStr(emptyScope);
        assertEquals("Empty scope string should be stored unchanged", emptyScope, model.getScopeStr());

        // Act & Assert: set a null value and verify the getter returns null
        model.setScopeStr(null);
        assertNull("Null scope string should result in a null getter", model.getScopeStr());
    }
}
