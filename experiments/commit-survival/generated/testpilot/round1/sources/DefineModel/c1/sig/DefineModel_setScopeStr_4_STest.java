package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#setScopeStr(String)}.
 *
 * The test verifies that the private {@code scopeStr} field is correctly
 * updated when the setter is invoked. Both a normal string value and a
 * {@code null} value are exercised within the same test method.
 */
public class DefineModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        DefineModel model = new DefineModel();

        // Act – set a regular non‑null value
        String firstValue = "LOCAL";
        model.setScopeStr(firstValue);

        // Assert – the private field should now contain the same value
        Field scopeStrField = DefineModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        assertEquals("The scopeStr field should contain the value set by setScopeStr",
                     firstValue, scopeStrField.get(model));

        // Act – set a null value
        model.setScopeStr(null);

        // Assert – the private field should now be null
        assertNull("The scopeStr field should be null after setting null",
                   scopeStrField.get(model));
    }
}
