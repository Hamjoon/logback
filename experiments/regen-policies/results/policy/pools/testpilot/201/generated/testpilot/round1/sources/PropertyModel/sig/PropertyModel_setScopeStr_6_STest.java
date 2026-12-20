package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#setScopeStr(String)}.
 */
public class PropertyModel_setScopeStr_6_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        PropertyModel pm = new PropertyModel();

        // -----------------------------------------------------------------
        // 1. Valid scope string – the internal 'scope' field must be set
        // -----------------------------------------------------------------
        pm.setScopeStr("system");
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scope = scopeField.get(pm);
        assertNotNull("Scope should not be null for a valid string", scope);
        // The enum constant name is expected to be upper‑cased.
        assertEquals("SYSTEM", scope.toString());

        // -----------------------------------------------------------------
        // 2. Null argument – the internal 'scope' field should become null
        // -----------------------------------------------------------------
        pm.setScopeStr(null);
        Object nullScope = scopeField.get(pm);
        assertNull("Scope should be null when setScopeStr(null) is called", nullScope);

        // -----------------------------------------------------------------
        // 3. Invalid scope string – an IllegalArgumentException is expected
        // -----------------------------------------------------------------
        try {
            pm.setScopeStr("invalidScopeValue");
            fail("Expected IllegalArgumentException for an unknown scope string");
        } catch (IllegalArgumentException expected) {
            // success – the method correctly rejected the invalid value
        }
    }
}
