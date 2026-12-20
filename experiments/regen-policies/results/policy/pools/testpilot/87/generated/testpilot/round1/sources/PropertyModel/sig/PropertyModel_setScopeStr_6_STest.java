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
        // 1) Verify that a lower‑case "system" string sets the enum to SYSTEM
        // -----------------------------------------------------------------
        pm.setScopeStr("system");
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scopeValue = scopeField.get(pm);
        // The enum type is declared inside PropertyModel, obtain it dynamically
        @SuppressWarnings("unchecked")
        Class<? extends Enum<?>> enumClass = (Class<? extends Enum<?>>) scopeValue.getClass();
        Enum<?> expectedSystem = Enum.valueOf(enumClass, "SYSTEM");
        assertEquals("Scope should be SYSTEM for \"system\"", expectedSystem, scopeValue);

        // -----------------------------------------------------------------
        // 2) Verify case‑insensitivity – upper‑case "SYSTEM" yields the same enum
        // -----------------------------------------------------------------
        pm.setScopeStr("SYSTEM");
        Object scopeValueUpper = scopeField.get(pm);
        assertEquals("Scope should be SYSTEM for \"SYSTEM\" (case‑insensitive)",
                expectedSystem, scopeValueUpper);

        // -----------------------------------------------------------------
        // 3) Verify that a null argument falls back to the default CONTEXT
        // -----------------------------------------------------------------
        pm.setScopeStr(null);
        Object scopeValueNull = scopeField.get(pm);
        Enum<?> expectedContext = Enum.valueOf(enumClass, "CONTEXT");
        assertEquals("Scope should default to CONTEXT when null is supplied",
                expectedContext, scopeValueNull);
    }
}
