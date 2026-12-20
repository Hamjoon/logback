package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.DefineModel.Scope;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() {
        DefineModel model = new DefineModel();

        // valid lower‑case value
        model.setScopeStr("local");
        assertEquals("local", model.getScopeStr());
        assertEquals(Scope.LOCAL, model.getScope());

        // valid upper‑case value (should be case‑insensitive)
        model.setScopeStr("SYSTEM");
        assertEquals("SYSTEM", model.getScopeStr());
        assertEquals(Scope.SYSTEM, model.getScope());

        // valid mixed‑case value
        model.setScopeStr("CoNtExT");
        assertEquals("CoNtExT", model.getScopeStr());
        assertEquals(Scope.CONTEXT, model.getScope());

        // null value – should clear both fields without throwing
        model.setScopeStr(null);
        assertNull(model.getScopeStr());
        assertNull(model.getScope());

        // invalid value – expect IllegalArgumentException
        try {
            model.setScopeStr("invalidScope");
            fail("Expected IllegalArgumentException for unsupported scope string");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("invalidScope"));
        }
    }
}
