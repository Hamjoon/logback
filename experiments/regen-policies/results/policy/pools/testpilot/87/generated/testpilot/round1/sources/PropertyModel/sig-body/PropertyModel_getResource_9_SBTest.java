package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_getResource_9_SBTest {

    @Test
    public void testGetResource() throws Exception {
        // Arrange: create a PropertyModel instance and inject a known resource value
        PropertyModel model = new PropertyModel();

        // The 'resource' field is likely private; use reflection to set it directly
        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        String expectedResource = "classpath:/my-config.xml";
        resourceField.set(model, expectedResource);

        // Act: retrieve the resource via the getter
        String actualResource = model.getResource();

        // Assert: the getter should return the value we injected
        assertEquals("The getResource() method should return the value set in the 'resource' field",
                     expectedResource, actualResource);
    }
}
