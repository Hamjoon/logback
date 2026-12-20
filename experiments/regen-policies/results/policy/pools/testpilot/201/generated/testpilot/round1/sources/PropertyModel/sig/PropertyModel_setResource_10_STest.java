package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link PropertyModel#setResource(String)}.
 */
public class PropertyModel_setResource_10_STest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act – set a non‑null resource
        String resourcePath = "classpath:my-config.xml";
        model.setResource(resourcePath);

        // Assert – the private field 'resource' must contain the supplied value
        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object storedValue = resourceField.get(model);
        assertEquals("The resource field should contain the value passed to setResource",
                     resourcePath, storedValue);

        // Act – set a null resource
        model.setResource(null);

        // Assert – the field should now be null
        assertNull("The resource field should be null after setting a null value",
                   resourceField.get(model));
    }
}
