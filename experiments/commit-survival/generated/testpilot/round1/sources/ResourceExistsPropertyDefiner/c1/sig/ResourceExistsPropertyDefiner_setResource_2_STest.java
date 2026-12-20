package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_STest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- Test with an existing resource (the compiled test class itself) ----
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";
        definer.setResource(existingResource);
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // ---- Test with a non‑existing resource ----
        String missingResource = "nonexistent_resource_12345.xyz";
        definer.setResource(missingResource);
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
