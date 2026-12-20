package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getResource_7_STest {

    @Test
    public void testGetResource() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the resource should be null
        assertNull("Resource should be null before it is set", model.getResource());

        // Define a test resource string
        String testResource = "classpath:logback-test.xml";

        // Set the resource on the model
        model.setResource(testResource);

        // Verify that getResource returns the value we set
        assertEquals("getResource should return the value set via setResource", testResource, model.getResource());
    }
}
