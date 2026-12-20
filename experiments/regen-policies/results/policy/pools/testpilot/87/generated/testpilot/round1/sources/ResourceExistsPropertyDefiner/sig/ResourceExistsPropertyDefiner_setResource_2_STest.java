package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_STest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expectedResource = "some/known/resource.txt";

        // Act – set a non‑null value
        definer.setResource(expectedResource);

        // Use reflection to read the private 'resource' field
        Field resourceField = ResourceExistsPropertyDefiner.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        Object actualValue = resourceField.get(definer);

        // Assert – the field should contain the value we set
        assertEquals("The resource field should be set to the provided string", expectedResource, actualValue);

        // Act – set a null value
        definer.setResource(null);
        Object nullValue = resourceField.get(definer);

        // Assert – the field should now be null
        assertNull("The resource field should be null after setting null", nullValue);
    }
}
