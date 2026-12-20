package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ResourceExistsPropertyDefiner#setResource(String)}.
 */
public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expectedResource = "some/imaginary/resource.txt";

        // Act
        definer.setResource(expectedResource);

        // Assert – use reflection to verify the private field was set correctly
        Field resourceField = ResourceExistsPropertyDefiner.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        String actualResource = (String) resourceField.get(definer);
        assertEquals("The resource field should contain the value passed to setResource()", 
                     expectedResource, actualResource);

        // Additional sanity check: setting a null value should result in a null field
        definer.setResource(null);
        String nullResource = (String) resourceField.get(definer);
        assertNull("The resource field should be null after setting null", nullResource);
    }
}
