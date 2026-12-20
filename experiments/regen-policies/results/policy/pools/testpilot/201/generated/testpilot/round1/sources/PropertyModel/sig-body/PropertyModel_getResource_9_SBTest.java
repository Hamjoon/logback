package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getResource_9_SBTest {

    @Test
    public void testGetResource() {
        // Arrange: create a PropertyModel and set a known resource value
        PropertyModel model = new PropertyModel();
        String expectedResource = "classpath:my-config.xml";
        model.setResource(expectedResource);

        // Act: retrieve the resource via the getter
        String actualResource = model.getResource();

        // Assert: the getter should return the exact value that was set
        assertEquals("getResource() should return the value set by setResource()", 
                     expectedResource, actualResource);
    }
}
