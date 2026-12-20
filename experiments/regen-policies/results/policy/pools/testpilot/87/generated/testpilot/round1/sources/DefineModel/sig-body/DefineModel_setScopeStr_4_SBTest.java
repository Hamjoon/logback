package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#setScopeStr(String)}.
 */
public class DefineModel_setScopeStr_4_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        DefineModel model = new DefineModel();

        // Act & Assert – set a non‑null value
        String expected = "myScope";
        model.setScopeStr(expected);

        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actual = scopeField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr", expected, actual);

        // Act & Assert – set a null value
        model.setScopeStr(null);
        Object actualNull = scopeField.get(model);
        assertNull("The scopeStr field should be null after setting null", actualNull);
    }
}
