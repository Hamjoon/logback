package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link ResourceExistsPropertyDefiner#setResource(String)}.
 *
 * The implementation of {@code ResourceExistsPropertyDefiner} has changed over
 * Logback versions – the backing field was called {@code resource} in older
 * releases and {@code resourcePath} in newer ones.  This test therefore looks
 * up the field reflectively, trying both possible names, so it works with any
 * supported version.
 */
public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    /**
     * Returns the {@code String} field that stores the resource name inside
     * {@link ResourceExistsPropertyDefiner}.  It first tries the historic name
     * {@code "resource"} and, if that fails, falls back to the newer name
     * {@code "resourcePath"}.
     */
    private static Field locateResourceField() throws NoSuchFieldException {
        try {
            Field f = ResourceExistsPropertyDefiner.class.getDeclaredField("resource");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            // newer Logback versions renamed the field
            Field f = ResourceExistsPropertyDefiner.class.getDeclaredField("resourcePath");
            f.setAccessible(true);
            return f;
        }
    }

    @Test
    public void testSetResource() throws Exception {
        // Arrange
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expectedResource = "some/imaginary/resource.txt";

        // Act
        definer.setResource(expectedResource);

        // Assert – verify the backing field was set correctly
        Field resourceField = locateResourceField();
        String actualResource = (String) resourceField.get(definer);
        assertEquals(
                "The resource field should contain the value passed to setResource()",
                expectedResource,
                actualResource
        );

        // Additional sanity check: setting a null value should result in a null field
        definer.setResource(null);
        String nullResource = (String) resourceField.get(definer);
        assertNull("The resource field should be null after setting null", nullResource);
    }
}
