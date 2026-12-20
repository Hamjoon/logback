package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#setResource(String)}.
 */
public class PropertyModel_setResource_10_SBTest {

    @Test
    public void testSetResource() {
        // Arrange
        PropertyModel model = new PropertyModel();
        String expectedResource = "classpath:my-config.xml";

        // Act
        model.setResource(expectedResource);

        // Assert – verify the private field was updated via reflection
        try {
            Field resourceField = PropertyModel.class.getDeclaredField("resource");
            resourceField.setAccessible(true);
            Object actualValue = resourceField.get(model);
            assertEquals("The resource field should contain the value passed to setResource()", 
                         expectedResource, actualValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'resource' field via reflection: " + e);
        }
    }
}
