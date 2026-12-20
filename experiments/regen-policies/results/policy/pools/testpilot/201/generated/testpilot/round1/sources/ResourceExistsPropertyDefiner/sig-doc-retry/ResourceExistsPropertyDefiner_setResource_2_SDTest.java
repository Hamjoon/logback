package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    @Test
    public void testSetResource() {
        // ---------- 1️⃣ Existing resource ----------
        // The class file of this test itself is always on the classpath
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";

        // Create a fresh definer, configure it and query the value
        ResourceExistsPropertyDefiner existingDefiner = new ResourceExistsPropertyDefiner();
        existingDefiner.setResource(existingResource);
        // No explicit start() is required – getPropertyValue performs the check lazily
        String existingResult = existingDefiner.getPropertyValue();

        // The property should evaluate to "true"
        assertEquals("true", existingResult);

        // ---------- 2️⃣ Non‑existing resource ----------
        String missingResource = "nonexistent_resource_12345.xyz";

        // Use a new instance to avoid any caching side‑effects
        ResourceExistsPropertyDefiner missingDefiner = new ResourceExistsPropertyDefiner();
        missingDefiner.setResource(missingResource);
        String missingResult = missingDefiner.getPropertyValue();

        // The property should evaluate to "false"
        assertEquals("false", missingResult);
    }
}
