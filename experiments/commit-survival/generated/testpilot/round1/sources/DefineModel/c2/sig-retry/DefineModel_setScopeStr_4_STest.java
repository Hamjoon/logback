package ch.qos.logback.core.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() {
        DefineModel model = new DefineModel();

        // valid lower‑case value
        model.setScopeStr("local");
        assertEquals("local", model.getScopeStr());

        // valid upper‑case value (should be case‑insensitive)
        model.setScopeStr("SYSTEM");
        assertEquals("SYSTEM", model.getScopeStr());

        // valid mixed‑case value
        model.setScopeStr("CoNtExT");
        assertEquals("CoNtExT", model.getScopeStr());

        // null value – should clear the field without throwing
        model.setScopeStr(null);
        assertNull(model.getScopeStr());

        // invalid value – expect IllegalArgumentException
        try {
            model.setScopeStr("invalidScope");
            fail("Expected IllegalArgumentException for unsupported scope string");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(),
                    org.hamcrest.Matchers.containsString("invalidScope"));
        }
    }
}
