package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#getScopeStr()}.
 */
public class DefineModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create an instance of DefineModel (assumes a public no‑arg constructor exists)
        DefineModel model = new DefineModel();

        // Use reflection to set the private field 'scopeStr' to a non‑null value
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(model, "myScope");

        // Verify that the getter returns the value we set
        assertEquals("myScope", model.getScopeStr());

        // Now set the field to null and verify the getter reflects that
        scopeField.set(model, null);
        assertNull(model.getScopeStr());
    }
}
