package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#setResource(String)}.
 */
public class PropertyModel_setResource_10_STest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange: create a fresh PropertyModel instance
        PropertyModel propertyModel = new PropertyModel();

        // Act: set a non‑null resource string
        String resourcePath = "classpath:my-config.xml";
        propertyModel.setResource(resourcePath);

        // Assert: the private field "resource" must contain the same value
        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object storedValue = resourceField.get(propertyModel);
        assertEquals("The resource field should be set to the supplied value", resourcePath, storedValue);

        // Act: set the resource to null (clearing it)
        propertyModel.setResource(null);

        // Assert: the field should now be null
        assertNull("The resource field should be null after setting null", resourceField.get(propertyModel));
    }
}
