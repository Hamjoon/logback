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

        // Act & Assert for a regular non‑null value
        String expected = "myScope";
        model.setScopeStr(expected);
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr",
                     expected, scopeField.get(model));

        // Act & Assert for a null value
        model.setScopeStr(null);
        assertNull("The scopeStr field should be null after setting null",
                   scopeField.get(model));
    }
}
