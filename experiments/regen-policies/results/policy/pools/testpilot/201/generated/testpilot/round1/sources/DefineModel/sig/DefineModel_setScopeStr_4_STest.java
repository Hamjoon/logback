package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link DefineModel#setScopeStr(String)}.
 * Verifies that the provided scope string is stored correctly inside the model.
 */
public class DefineModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange: create a fresh DefineModel instance
        DefineModel model = new DefineModel();

        // Act: set a scope string
        String expectedScope = "context";
        model.setScopeStr(expectedScope);

        // Assert: the private field 'scopeStr' should contain the same value
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actual = scopeField.get(model);
        assertEquals("The scopeStr field should be set to the value passed to setScopeStr",
                     expectedScope, actual);
    }
}
