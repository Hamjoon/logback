package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_STest {

    /**
     * Verifies that {@link ResourceExistsPropertyDefiner#setResource(String)} correctly
     * stores the supplied value by checking the observable behaviour of
     * {@link ResourceExistsPropertyDefiner#getPropertyValue()}.
     *
     * <p>The test does not rely on the internal field name (which may change between
     * Logback versions) but instead uses the public API to infer that the value was
     * stored.</p>
     */
    @Test
    public void testSetResource() {
        // Arrange
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Use a resource that is guaranteed to exist: the class file of this test itself.
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";

        // Act – set a non‑null, existing resource
        definer.setResource(existingResource);
        String result = definer.getPropertyValue();

        // Assert – the property value should be "true" because the resource exists
        assertEquals("When a valid resource is set, getPropertyValue() must return \"true\"",
                     "true", result);

        // Act – set a null value
        definer.setResource(null);
        String nullResult = definer.getPropertyValue();

        // Assert – the property value should be null when the resource is not set
        assertNull("When the resource is set to null, getPropertyValue() must return null",
                   nullResult);
    }
}
