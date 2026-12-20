package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class PropertyModel_setScopeStr_6_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();
        String expected = "myScope";

        // Act
        model.setScopeStr(expected);

        // Assert – verify the private field was set correctly
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        Object actual = scopeStrField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr", expected, actual);

        // Additional check: setting the value to null should result in a null field
        model.setScopeStr(null);
        assertNull("The scopeStr field should be null after setting null", scopeStrField.get(model));
    }
}
