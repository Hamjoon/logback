package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBDTest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expectedResource = "logback-test.xml";

        // Act – set a non‑null resource
        definer.setResource(expectedResource);

        // Use reflection to read the private field that stores the value
        Field resourceField = ResourceExistsPropertyDefiner.class.getDeclaredField("resourceStr");
        resourceField.setAccessible(true);
        Object actualValue = resourceField.get(definer);

        // Assert – the field should contain the value we set
        assertEquals("The resourceStr field should be set to the provided string", expectedResource, actualValue);

        // Act – set a null resource
        definer.setResource(null);
        Object nullValue = resourceField.get(definer);

        // Assert – the field should now be null
        assertNull("The resourceStr field should be null after setting null", nullValue);
    }
}
