package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#getScopeStr()}.
 */
public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the default scope should be unset.
        TimestampModel model = new TimestampModel();
        assertNull("When no scope is set, getScopeStr() should return null", model.getScopeStr());

        // Access the private enum field that backs the scope value.
        Field scopeField = TimestampModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Class<?> enumType = scopeField.getType();

        // Use the first enum constant as a representative value.
        Object enumConstant = enumType.getEnumConstants()[0];
        scopeField.set(model, enumConstant);

        // Now getScopeStr() should reflect the enum constant's name.
        String scopeStr = model.getScopeStr();
        assertNotNull("After setting a scope, getScopeStr() must not return null", scopeStr);
        assertEquals("The returned scope string should match the enum constant's name",
                enumConstant.toString(), scopeStr);
    }
}
