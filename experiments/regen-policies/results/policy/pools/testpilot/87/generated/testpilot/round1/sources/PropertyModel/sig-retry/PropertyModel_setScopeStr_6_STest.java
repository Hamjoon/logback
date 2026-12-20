package ch.qos.logback.core.model;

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
        // 1) Verify that a lower‑case "system" string sets the enum to SYSTEM
        // -----------------------------------------------------------------
        pm.setScopeStr("system");
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scopeValue = scopeField.get(pm);
        assertTrue("Scope field should hold an enum value", scopeValue instanceof Enum);
        assertEquals("Scope should be SYSTEM for \"system\"",
                "SYSTEM", ((Enum<?>) scopeValue).name());

        // -----------------------------------------------------------------
        // 2) Verify case‑insensitivity – upper‑case "SYSTEM" yields the same enum
        // -----------------------------------------------------------------
        pm.setScopeStr("SYSTEM");
        Object scopeValueUpper = scopeField.get(pm);
        assertTrue("Scope field should hold an enum value", scopeValueUpper instanceof Enum);
        assertEquals("Scope should be SYSTEM for \"SYSTEM\" (case‑insensitive)",
                "SYSTEM", ((Enum<?>) scopeValueUpper).name());

        // -----------------------------------------------------------------
        // 3) Verify that a null argument falls back to the default CONTEXT
        // -----------------------------------------------------------------
        pm.setScopeStr(null);
        Object scopeValueNull = scopeField.get(pm);
        assertTrue("Scope field should hold an enum value", scopeValueNull instanceof Enum);
        assertEquals("Scope should default to CONTEXT when null is supplied",
                "CONTEXT", ((Enum<?>) scopeValueNull).name());
    }
}
