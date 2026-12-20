package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.PropertyScope;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#getScopeStr()}.
 */
public class PropertyModel_getScopeStr_5_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh model instance
        PropertyModel model = new PropertyModel();

        // Access the private 'scope' field via reflection
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);

        // 1. When the scope is set to a known enum constant, the string representation should match.
        scopeField.set(model, PropertyScope.CONTEXT);
        assertEquals("CONTEXT", model.getScopeStr());

        // 2. When the scope is cleared (null), the method should return null.
        scopeField.set(model, null);
        assertNull(model.getScopeStr());
    }
}
