package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_STest {

    @Test
    public void testSetResource() {
        // ----- case 1: resource that definitely exists on the classpath -----
        ResourceExistsPropertyDefiner existsDefiner = new ResourceExistsPropertyDefiner();
        // The .class file of this very class is guaranteed to be on the classpath.
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class";
        existsDefiner.setResource(existingResource);
        // No explicit start() call – getPropertyValue() triggers the evaluation.
        assertEquals("true", existsDefiner.getPropertyValue());

        // ----- case 2: resource that does NOT exist -----
        ResourceExistsPropertyDefiner missingDefiner = new ResourceExistsPropertyDefiner();
        String missingResource = "nonexistent/path/does_not_exist.xyz";
        missingDefiner.setResource(missingResource);
        // Again, just query the property value.
        assertEquals("false", missingDefiner.getPropertyValue());
    }
}
