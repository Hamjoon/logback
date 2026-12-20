package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getResource_7_STest {

    @Test
    public void testGetResource() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // Initially the resource should be null
        assertNull("Resource should be null before it is set", model.getResource());

        // Set a resource value and verify the getter returns it
        String expectedResource = "classpath:my-config.xml";
        model.setResource(expectedResource);
        assertEquals("Getter should return the value set via setter", expectedResource, model.getResource());
    }
}
