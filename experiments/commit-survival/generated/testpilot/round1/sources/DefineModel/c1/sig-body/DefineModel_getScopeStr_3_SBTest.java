package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance
        DefineModel model = new DefineModel();

        // By default the scope string should be null
        assertNull("Default scopeStr should be null", model.getScopeStr());

        // Use reflection to set the private field 'scopeStr'
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        String expected = "myTestScope";
        scopeField.set(model, expected);

        // Verify that getScopeStr returns the value we injected
        assertEquals("getScopeStr should return the value set via reflection", expected, model.getScopeStr());
    }
}
