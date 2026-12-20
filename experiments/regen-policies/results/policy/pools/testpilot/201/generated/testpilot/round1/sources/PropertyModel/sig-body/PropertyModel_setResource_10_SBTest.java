package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setResource_10_SBTest {

    @Test
    public void testSetResource() throws Exception {
        PropertyModel model = new PropertyModel();

        // Verify normal string assignment
        String resourcePath = "classpath:my-config.xml";
        model.setResource(resourcePath);

        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object storedValue = resourceField.get(model);
        assertEquals("The resource field should contain the value set via setResource()", resourcePath, storedValue);

        // Verify that setting null clears the field
        model.setResource(null);
        storedValue = resourceField.get(model);
        assertNull("The resource field should be null after setting null via setResource()", storedValue);
    }
}
