package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_setScopeStr_6_STest {

    @Test
    public void testSetScopeStr() {
        PropertyModel pm = new PropertyModel();

        // valid lower‑case value
        pm.setScopeStr("local");
        assertEquals("Scope should be LOCAL for \"local\"",
                "LOCAL", pm.getScopeStr().toUpperCase());

        // valid upper‑case value
        pm.setScopeStr("SYSTEM");
        assertEquals("Scope should be SYSTEM for \"SYSTEM\"",
                "SYSTEM", pm.getScopeStr().toUpperCase());

        // valid mixed‑case value
        pm.setScopeStr("CoNtExT");
        assertEquals("Scope should be CONTEXT for \"CoNtExT\"",
                "CONTEXT", pm.getScopeStr().toUpperCase());

        // null should reset to default (LOCAL)
        pm.setScopeStr(null);
        assertEquals("Scope should default to LOCAL when null is supplied",
                "LOCAL", pm.getScopeStr().toUpperCase());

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
