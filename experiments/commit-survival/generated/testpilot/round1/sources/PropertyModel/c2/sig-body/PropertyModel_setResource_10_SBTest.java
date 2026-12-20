package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setResource_10_SBTest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act & Assert: set a non‑null resource and verify the private field is updated
        String expectedResource = "classpath:my-config.xml";
        model.setResource(expectedResource);

        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object actualResource = resourceField.get(model);
        assertEquals("The resource field should contain the value passed to setResource()", 
                     expectedResource, actualResource);

        // Act & Assert: set a null resource and verify the private field becomes null
        model.setResource(null);
        Object nullResource = resourceField.get(model);
        assertNull("The resource field should be null after setting a null value", nullResource);
    }
}
