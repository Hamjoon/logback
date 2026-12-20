package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBTest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Test with a resource that is known to exist on the classpath.
        // The class file of ResourceExistsPropertyDefiner itself is guaranteed to be present.
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class";
        definer.setResource(existingResource);
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // Test with a resource that does not exist.
        String nonExistingResource = "nonexistent.resource";
        definer.setResource(nonExistingResource);
        String nonExistingResult = definer.getPropertyValue();
        assertEquals("false", nonExistingResult);
    }
}
