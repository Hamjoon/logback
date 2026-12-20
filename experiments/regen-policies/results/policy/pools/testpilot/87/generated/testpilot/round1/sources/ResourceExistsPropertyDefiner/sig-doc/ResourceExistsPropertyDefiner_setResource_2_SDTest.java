package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- Test with a resource that definitely exists (the .class file of this test) ----
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";
        definer.setResource(existingResource);
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // ---- Test with a resource that does NOT exist ----
        String missingResource = "nonexistent/path/to/resource.xyz";
        definer.setResource(missingResource);
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
