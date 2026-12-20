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
        // Create a fresh instance of DefineModel.
        DefineModel model = new DefineModel();

        // --------------------------------------------------------------------
        // Scenario 1: a normal (non‑null) scope string.
        // --------------------------------------------------------------------
        String expected = "myTestScope";

        // Use reflection to set the private field `scopeStr` because the
        // class under test does not expose a public mutator.
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection",
                     expected, model.getScopeStr());

        // --------------------------------------------------------------------
        // Scenario 2: the scope string is null.
        // --------------------------------------------------------------------
        scopeField.set(model, null);
        assertNull("Getter should return null when the internal field is null",
                   model.getScopeStr());
    }
}
