package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Instance with no scope set – should return null
        DefineModel modelWithoutScope = new DefineModel();
        assertNull("Scope string should be null when scope is not set", modelWithoutScope.getScopeStr());

        // Instance with a specific scope set via reflection
        DefineModel modelWithScope = new DefineModel();
        Field scopeField = DefineModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);

        // Set the enum value using Enum.valueOf to avoid direct reference to the inner enum type
        Class<?> enumType = scopeField.getType(); // should be the Scope enum class
        Object localEnum = Enum.valueOf((Class<Enum>) enumType, "LOCAL");
        scopeField.set(modelWithScope, localEnum);
        assertEquals("LOCAL", modelWithScope.getScopeStr());

        // Change the scope to another value and verify again
        Object contextEnum = Enum.valueOf((Class<Enum>) enumType, "CONTEXT");
        scopeField.set(modelWithScope, contextEnum);
        assertEquals("CONTEXT", modelWithScope.getScopeStr());
    }
}
