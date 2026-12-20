package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setResource_8_STest {

    @Test
    public void testSetResource() {
        // Arrange: create an IncludeModel instance and a sample resource string
        IncludeModel includeModel = new IncludeModel();
        String expectedResource = "config/logback-test.xml";

        // Act: set the resource on the model
        includeModel.setResource(expectedResource);

        // Assert: the getter should return the same value that was set
        assertEquals("The resource should be stored and returned unchanged",
                     expectedResource, includeModel.getResource());
    }
}
