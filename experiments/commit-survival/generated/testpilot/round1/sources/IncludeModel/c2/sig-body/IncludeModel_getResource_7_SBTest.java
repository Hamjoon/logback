package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getResource_7_SBTest {

    @Test
    public void testGetResource() {
        // Create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // By default the resource should be null (no value has been set yet)
        assertNull("Resource should be null before it is set", includeModel.getResource());

        // Define a test resource string
        String testResource = "classpath:my-config.xml";

        // Set the resource using the public setter (the real IncludeModel provides setResource)
        includeModel.setResource(testResource);

        // Verify that getResource returns the exact value that was set
        assertEquals("getResource should return the value set via setResource", testResource, includeModel.getResource());

        // Change the resource to another value and verify again
        String anotherResource = "file:/tmp/other-config.xml";
        includeModel.setResource(anotherResource);
        assertEquals("getResource should reflect the most recent value set", anotherResource, includeModel.getResource());
    }
}
