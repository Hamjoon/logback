package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setResource_10_STest {

    @Test
    public void testSetResource() throws Exception {
        PropertyModel pm = new PropertyModel();

        // Test setting a non‑null resource
        String resourceValue = "classpath:my-config.xml";
        pm.setResource(resourceValue);

        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object storedValue = resourceField.get(pm);
        assertEquals("The resource field should contain the value passed to setResource()", resourceValue, storedValue);

        // Test setting a null resource
        pm.setResource(null);
        Object storedNull = resourceField.get(pm);
        assertNull("The resource field should be null after calling setResource(null)", storedNull);
    }
}
