package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getResource_7_STest {

    @Test
    public void testGetResource() {
        // Create a fresh IncludeModel instance – the resource should be null initially.
        IncludeModel includeModel = new IncludeModel();
        assertNull("Resource should be null before it is set", includeModel.getResource());

        // Set a resource value and verify that the getter returns the same value.
        String expectedResource = "classpath:my-config.xml";
        includeModel.setResource(expectedResource);
        assertEquals("Getter should return the value set via setter", expectedResource, includeModel.getResource());

        // Change the resource to another value to ensure the getter reflects updates.
        String anotherResource = "file:/etc/logback.xml";
        includeModel.setResource(anotherResource);
        assertEquals("Getter should reflect the most recent value set", anotherResource, includeModel.getResource());
    }
}
