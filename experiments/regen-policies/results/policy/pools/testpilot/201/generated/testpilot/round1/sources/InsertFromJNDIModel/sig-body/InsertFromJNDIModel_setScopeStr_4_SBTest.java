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
        String expected = "myScope";

        // Act
        model.setScopeStr(expected);

        // Assert – use reflection to read the private field 'scopeStr'
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actual = scopeField.get(model);
        assertEquals("The scopeStr field should be set to the value passed to setScopeStr()", expected, actual);

        // Additional check: setting to null should store null
        model.setScopeStr(null);
        Object actualNull = scopeField.get(model);
        assertNull("The scopeStr field should be null after setting null", actualNull);
    }
}
