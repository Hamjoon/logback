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

        // Assert: the private field 'scopeStr' must contain the exact string we passed
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        Object scopeStrValue = scopeStrField.get(model);
        assertEquals("local", scopeStrValue);

        // Assert: the private enum field 'scope' must be set to the corresponding enum constant
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scopeEnum = scopeField.get(model);
        assertNotNull("Scope enum should not be null for a valid string", scopeEnum);

        // The enum constant name should match the upper‑cased version of the input string
        String expectedEnumName = "LOCAL";
        assertEquals(expectedEnumName, scopeEnum.toString());

        // Additional sanity check: passing null should clear both fields
        model.setScopeStr(null);
        assertNull("scopeStr should be null after setting null", scopeStrField.get(model));
        assertNull("scope enum should be null after setting null", scopeField.get(model));
    }
}
