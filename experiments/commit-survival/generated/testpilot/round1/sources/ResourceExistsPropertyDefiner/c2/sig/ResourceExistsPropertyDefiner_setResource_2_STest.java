package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_STest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Test with a resource that is guaranteed to exist: the class file of ResourceExistsPropertyDefiner itself.
        String existingResource = ResourceExistsPropertyDefiner.class.getName().replace('.', '/') + ".class";
        definer.setResource(existingResource);
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // Test with a resource that does not exist.
        String nonExistingResource = "nonexistent_resource_12345.xyz";
        definer.setResource(nonExistingResource);
        String nonExistingResult = definer.getPropertyValue();
        assertEquals("false", nonExistingResult);
    }
}
