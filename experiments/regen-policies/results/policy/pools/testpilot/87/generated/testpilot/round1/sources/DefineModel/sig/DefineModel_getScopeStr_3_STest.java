package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance of DefineModel
        DefineModel model = new DefineModel();

        // -----------------------------------------------------------------
        // 1. When the internal 'scope' field is null, getScopeStr() should
        //    return null.
        // -----------------------------------------------------------------
        Field scopeField = DefineModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(model, null);
        assertNull("Scope is null, so getScopeStr() must return null", model.getScopeStr());

        // -----------------------------------------------------------------
        // 2. When the internal 'scope' field is set to a known enum constant,
        //    getScopeStr() should return the enum name as a String.
        // -----------------------------------------------------------------
        // The enum type is DefineModel.Scope (a static inner enum).  We obtain
        // the enum constant via reflection to avoid compile‑time coupling.
        Class<?> scopeEnumClass = Class.forName("ch.qos.logback.core.model.DefineModel$Scope");
        Object localEnumConstant = Enum.valueOf((Class<Enum>) scopeEnumClass, "LOCAL");

        // Set the private 'scope' field to the enum constant.
        scopeField.set(model, localEnumConstant);

        // Verify that the string representation matches the enum name.
        assertEquals("When scope is LOCAL, getScopeStr() must return \"LOCAL\"",
                     "LOCAL", model.getScopeStr());
    }
}
