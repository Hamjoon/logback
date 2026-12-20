package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setResource_8_STest {

    @Test
    public void testSetResource() {
        // Arrange: create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // Act & Assert: set a non‑null resource and verify it is stored correctly
        String firstResource = "classpath:logback-test.xml";
        includeModel.setResource(firstResource);
        assertEquals("The resource should be set to the first value", firstResource, includeModel.getResource());

        // Act & Assert: change the resource to another value and verify the update
        String secondResource = "file:/tmp/another-logback.xml";
        includeModel.setResource(secondResource);
        assertEquals("The resource should be updated to the second value", secondResource, includeModel.getResource());

        // Act & Assert: set the resource to null and verify that the getter returns null
        includeModel.setResource(null);
        assertNull("The resource should be null after setting null", includeModel.getResource());
    }
}
