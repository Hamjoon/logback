package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test class for {@link PropertyModel#getScopeStr()}.
 */
public class PropertyModel_getScopeStr_5_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the default scope should be null.
        PropertyModel pm = new PropertyModel();
        assertNull("When scope is not set, getScopeStr() should return null", pm.getScopeStr());

        // Obtain the enum class that represents the possible scopes.
        Class<?> scopeEnumClass = Class.forName("ch.qos.logback.core.model.Scope");

        // Use the enum constant named LOCAL (any valid constant works for the test).
        Object localScope = Enum.valueOf((Class<Enum>) scopeEnumClass, "LOCAL");

        // Inject the enum constant into the private 'scope' field of PropertyModel via reflection.
        Field scopeField = PropertyModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(pm, localScope);

        // Verify that getScopeStr() now returns the expected string representation.
        // The implementation returns the enum name, so we expect "LOCAL".
        assertEquals("When scope is set to LOCAL, getScopeStr() should return \"LOCAL\"",
                     "LOCAL", pm.getScopeStr());
    }
}
