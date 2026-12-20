package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_STest {

    @Test
    public void testGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- existing resource -------------------------------------------------
        // Use the compiled test class itself as a guaranteed existing resource.
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner_getResource_1_STest.class";
        definer.setResource(existingResource);
        String found = definer.getResource();
        assertEquals("The existing resource should be returned unchanged.", existingResource, found);

        // ---- non‑existing resource ---------------------------------------------
        String missingResource = "nonexistent-xyz-12345";
        definer.setResource(missingResource);
        String notFound = definer.getResource();
        assertEquals("A missing resource is still returned as the configured value.", missingResource, notFound);
    }
}
