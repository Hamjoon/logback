package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setResource_10_SBTest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act
        String expected = "classpath:my-config.xml";
        model.setResource(expected);

        // Assert using reflection to verify the private field was set correctly
        Field resourceField = PropertyModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object actual = resourceField.get(model);
        assertEquals("The resource field should be set to the value passed to setResource()", expected, actual);

        // Additional check: setting to null should store null
        model.setResource(null);
        Object actualNull = resourceField.get(model);
        assertNull("The resource field should be null after setting null", actualNull);
    }
}
