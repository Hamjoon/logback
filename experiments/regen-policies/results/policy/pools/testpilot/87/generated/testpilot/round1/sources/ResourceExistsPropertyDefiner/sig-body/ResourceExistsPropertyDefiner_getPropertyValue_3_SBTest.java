package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. resource not set (null) -> should log an error and return null
        definer.setResource(null);
        assertNull("When resource is null the property value must be null", definer.getPropertyValue());

        // 2. resource set to a non‑existent path -> should return "false"
        definer.setResource("nonexistent/resource/that/does/not/exist.txt");
        assertEquals("When resource does not exist the property value must be \"false\"",
                     "false", definer.getPropertyValue());

        // 3. resource set to an existing class‑path resource -> should return "true"
        // Use a known class that is always on the class‑path (this test class itself)
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";
        definer.setResource(existingResource);
        // sanity check that the resource can really be found via Loader
        assertNotNull("Sanity check – the test class resource must be loadable",
                      Loader.getResourceBySelfClassLoader(existingResource));
        assertEquals("When resource exists the property value must be \"true\"",
                     "true", definer.getPropertyValue());
    }
}
