package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getResource_7_SBTest {

    @Test
    public void testGetResource() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the resource should be null
        assertNull("Default resource should be null", model.getResource());

        // Define a test resource string
        String expectedResource = "classpath:my-config.xml";

        // Set the resource using the public setter
        model.setResource(expectedResource);

        // Verify that getResource returns the value that was set
        assertEquals("getResource should return the value set via setResource",
                     expectedResource, model.getResource());
    }
}
