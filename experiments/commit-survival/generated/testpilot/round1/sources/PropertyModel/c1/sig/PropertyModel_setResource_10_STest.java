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
        PropertyModel propertyModel = new PropertyModel();
        String expectedResource = "classpath:my-config.xml";

        // Act
        propertyModel.setResource(expectedResource);

        // Assert
        // Try to read the private field named "resource" via reflection.
        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object actualResource = resourceField.get(propertyModel);
        assertEquals("The resource field should be set to the provided value",
                expectedResource, actualResource);
    }
}
