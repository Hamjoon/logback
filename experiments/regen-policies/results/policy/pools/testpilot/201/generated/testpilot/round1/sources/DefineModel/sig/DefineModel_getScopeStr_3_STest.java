package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.DefineModel.Scope;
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
        scopeField.set(modelWithScope, Scope.LOCAL);

        // Verify that getScopeStr returns the enum name
        assertEquals("LOCAL", modelWithScope.getScopeStr());

        // Change the scope to another value and verify again
        scopeField.set(modelWithScope, Scope.CONTEXT);
        assertEquals("CONTEXT", modelWithScope.getScopeStr());
    }
}
