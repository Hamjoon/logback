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
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act
        model.setScopeStr("local");

        // -----------------------------------------------------------------
        // Verify the private field 'scopeStr' contains the exact string we passed
        // -----------------------------------------------------------------
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        Object scopeStrValue = scopeStrField.get(model);
        assertEquals("local", scopeStrValue);

        // -----------------------------------------------------------------
        // Verify the enum field is set correctly.
        // Instead of accessing the private enum field directly (its name may vary
        // across Logback versions), we use the public getter which is guaranteed
        // to exist.
        // -----------------------------------------------------------------
        assertNotNull("Scope enum should not be null for a valid string", model.getScope());

        // The enum constant name should match the upper‑cased version of the input string
        String expectedEnumName = "LOCAL";
        assertEquals(expectedEnumName, model.getScope().toString());

        // -----------------------------------------------------------------
        // Additional sanity check: passing null should clear both fields
        // -----------------------------------------------------------------
        model.setScopeStr(null);

        // 'scopeStr' must be cleared
        assertNull("scopeStr should be null after setting null", scopeStrField.get(model));

        // The enum must also be cleared
        assertNull("scope enum should be null after setting null", model.getScope());
    }
}
