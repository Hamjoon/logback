package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#getScopeStr()}.
 */
public class PropertyModel_getScopeStr_5_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance
        PropertyModel model = new PropertyModel();

        // -----------------------------------------------------------------
        // 1) Verify that the default value is null (the field is not set yet)
        // -----------------------------------------------------------------
        assertNull("Default scopeStr should be null", model.getScopeStr());

        // -----------------------------------------------------------------
        // 2) Set a non‑null value via reflection (PropertyModel does not expose a setter)
        // -----------------------------------------------------------------
        String expected = "myScope";
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        scopeStrField.set(model, expected);

        // -----------------------------------------------------------------
        // 3) Verify that getScopeStr returns the value we injected
        // -----------------------------------------------------------------
        assertEquals("getScopeStr should return the value set via reflection", expected, model.getScopeStr());

        // -----------------------------------------------------------------
        // 4) Change the value to another string and verify again
        // -----------------------------------------------------------------
        String another = "anotherScope";
        scopeStrField.set(model, another);
        assertEquals("getScopeStr should reflect the updated value", another, model.getScopeStr());
    }
}
