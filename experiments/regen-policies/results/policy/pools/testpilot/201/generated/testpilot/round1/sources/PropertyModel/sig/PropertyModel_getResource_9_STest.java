package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getResource_9_STest {

    @Test
    public void testGetResource() {
        // Arrange: create a PropertyModel and set a known resource value
        PropertyModel propertyModel = new PropertyModel();
        String expectedResource = "classpath:my-config.xml";
        propertyModel.setResource(expectedResource);

        // Act: retrieve the resource via the getter
        String actualResource = propertyModel.getResource();

        // Assert: the getter should return the exact value that was set
        assertEquals("The getResource() method should return the value set by setResource()", 
                     expectedResource, actualResource);
    }
}
