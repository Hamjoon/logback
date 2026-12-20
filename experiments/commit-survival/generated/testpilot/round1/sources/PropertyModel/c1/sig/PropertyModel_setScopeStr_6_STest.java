package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.PropertyModel.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_setScopeStr_6_STest {

    @Test
    public void testSetScopeStr() {
        PropertyModel pm = new PropertyModel();

        // valid lower‑case value
        pm.setScopeStr("local");
        assertEquals("Scope should be LOCAL for \"local\"", Scope.LOCAL, pm.getScope());

        // valid upper‑case value
        pm.setScopeStr("SYSTEM");
        assertEquals("Scope should be SYSTEM for \"SYSTEM\"", Scope.SYSTEM, pm.getScope());

        // valid mixed‑case value
        pm.setScopeStr("CoNtExT");
        assertEquals("Scope should be CONTEXT for \"CoNtExT\"", Scope.CONTEXT, pm.getScope());

        // null should reset to default (LOCAL)
        pm.setScopeStr(null);
        assertEquals("Scope should default to LOCAL when null is supplied", Scope.LOCAL, pm.getScope());

        // invalid value should raise an IllegalArgumentException
        try {
            pm.setScopeStr("invalidScope");
            fail("Expected IllegalArgumentException for an unknown scope string");
        } catch (IllegalArgumentException e) {
            // expected path
            assertTrue(e.getMessage().contains("invalidScope"));
        }
    }
}
