package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_setScopeStr_4_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        String expectedScope = "myScope";

        // Act
        model.setScopeStr(expectedScope);

        // Assert: use reflection to read the private field 'scopeStr'
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actualScope = scopeField.get(model);

        assertEquals("The scopeStr field should be set to the provided value",
                     expectedScope, actualScope);
    }
}
