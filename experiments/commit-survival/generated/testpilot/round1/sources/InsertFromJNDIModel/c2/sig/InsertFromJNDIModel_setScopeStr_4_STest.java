package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Verify default is null (or whatever the implementation defines)
        assertNull("Initial scopeStr should be null", model.getScopeStr());

        // Set a normal non‑empty value and verify it is stored correctly
        String normalScope = "java:comp/env";
        model.setScopeStr(normalScope);
        assertEquals("Scope string should be set to the provided value", normalScope, model.getScopeStr());

        // Set an empty string and verify it is stored as‑is
        String emptyScope = "";
        model.setScopeStr(emptyScope);
        assertEquals("Empty scope string should be stored unchanged", emptyScope, model.getScopeStr());

        // Set null and verify the getter reflects the null assignment
        model.setScopeStr(null);
        assertNull("Scope string should be null after setting null", model.getScopeStr());
    }
}
