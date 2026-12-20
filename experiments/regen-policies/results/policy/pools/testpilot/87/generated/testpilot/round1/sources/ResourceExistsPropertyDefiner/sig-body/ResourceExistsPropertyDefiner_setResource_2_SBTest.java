package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBTest {

    @Test
    public void testSetResource() {
        // ----- case 1: a resource that definitely exists (the class file of this class) -----
        ResourceExistsPropertyDefiner existingDefiner = new ResourceExistsPropertyDefiner();
        // Build the class‑path resource name for this class (e.g. "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class")
        String existingResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/') + ".class";
        existingDefiner.setResource(existingResource);
        // start() triggers the internal evaluation logic
        existingDefiner.start();
        // The property value should be the string "true" because the resource is on the classpath
        assertEquals("true", existingDefiner.getPropertyValue());

        // ----- case 2: a resource that does NOT exist -----
        ResourceExistsPropertyDefiner missingDefiner = new ResourceExistsPropertyDefiner();
        String missingResource = "nonexistent_resource_12345.xyz";
        missingDefiner.setResource(missingResource);
        missingDefiner.start();
        // The property value should be the string "false" because the resource cannot be found
        assertEquals("false", missingDefiner.getPropertyValue());
    }
}
