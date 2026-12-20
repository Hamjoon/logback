package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getResource_9_STest {

    @Test
    public void testGetResource() {
        // Create a fresh PropertyModel instance
        PropertyModel propertyModel = new PropertyModel();

        // By default the resource should be null
        assertNull("Resource should be null before it is set", propertyModel.getResource());

        // Define a test resource string
        String testResource = "classpath:my-config.properties";

        // Set the resource on the model
        propertyModel.setResource(testResource);

        // Verify that getResource returns the value that was set
        assertEquals("getResource should return the value set via setResource",
                     testResource, propertyModel.getResource());
    }
}
