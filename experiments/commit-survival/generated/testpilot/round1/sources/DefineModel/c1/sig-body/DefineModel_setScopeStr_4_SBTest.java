package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_setScopeStr_4_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        DefineModel model = new DefineModel();

        // Act – set a non‑null scope string
        model.setScopeStr("myScope");

        // Use reflection to read the private field 'scopeStr'
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        String storedScope = (String) scopeField.get(model);

        // Assert – the field should contain the value we set
        assertEquals("myScope", storedScope);

        // Act – set a null scope string
        model.setScopeStr(null);
        String storedNullScope = (String) scopeField.get(model);

        // Assert – the field should now be null
        assertNull(storedNullScope);
    }
}
