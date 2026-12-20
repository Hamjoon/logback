package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getResource_9_STest {

    @Test
    public void testGetResource() {
        // Arrange: create a fresh PropertyModel instance
        PropertyModel propertyModel = new PropertyModel();

        // Assert: the default value of resource should be null
        assertNull("Resource should be null before it is set", propertyModel.getResource());

        // Act: set a specific resource string
        String expectedResource = "classpath:my-config.xml";
        propertyModel.setResource(expectedResource);

        // Assert: getResource should now return the value that was set
        assertEquals("getResource should return the value set via setResource",
                     expectedResource, propertyModel.getResource());
    }
}
