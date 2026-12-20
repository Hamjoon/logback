package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_getScopeStr_5_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Arrange: create a PropertyModel instance and inject a value into the private field "scopeStr"
        PropertyModel model = new PropertyModel();

        // Use reflection to set the private field "scopeStr" to a known value
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        String expectedScope = "myCustomScope";
        scopeStrField.set(model, expectedScope);

        // Act: retrieve the value via the public getter
        String actualScope = model.getScopeStr();

        // Assert: the getter should return the exact value that was injected
        assertEquals("The getter should return the value stored in the private field", expectedScope, actualScope);
    }
}
