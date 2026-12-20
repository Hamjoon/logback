package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. Set a resource that is known to exist on the classpath.
        //    Use the class file of this test itself (or any class that is guaranteed to be on the classpath).
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class";
        definer.setResource(existingResource);
        // start the definer to satisfy the lifecycle contract (no‑op for this class but safe)
        definer.start();
        String resultExisting = definer.getPropertyValue();
        assertEquals("true", resultExisting);

        // 2. Set a resource that does NOT exist.
        String missingResource = "nonexistent/resource/xyz12345";
        definer.setResource(missingResource);
        // restart to re‑evaluate the new setting
        definer.stop();
        definer.start();
        String resultMissing = definer.getPropertyValue();
        assertEquals("false", resultMissing);
    }
}
