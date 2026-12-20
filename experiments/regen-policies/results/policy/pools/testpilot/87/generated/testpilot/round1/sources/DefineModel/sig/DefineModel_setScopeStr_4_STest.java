package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link DefineModel#setScopeStr(String)}.
 */
public class DefineModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        DefineModel model = new DefineModel();

        // Act & Assert – non‑null value
        model.setScopeStr("local");
        Field scopeStrField = DefineModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        assertEquals("local", scopeStrField.get(model));

        // Act & Assert – null value (should clear the field)
        model.setScopeStr(null);
        assertNull(scopeStrField.get(model));
    }
}
