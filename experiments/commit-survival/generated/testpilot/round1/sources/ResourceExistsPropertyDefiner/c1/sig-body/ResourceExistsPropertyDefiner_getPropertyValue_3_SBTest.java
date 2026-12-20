package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. null resource -> should return null
        definer.setResource(null);
        assertNull("When resource is null, getPropertyValue() must return null", definer.getPropertyValue());

        // 2. empty resource -> should return null
        definer.setResource("");
        assertNull("When resource is empty, getPropertyValue() must return null", definer.getPropertyValue());

        // 3. existing class‑path resource -> should return "true"
        // Use the fully‑qualified class name of this test class as a resource that is guaranteed to be on the classpath.
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner_getPropertyValue_3_SBTest.class";
        definer.setResource(existingResource);
        assertEquals("When the resource exists, getPropertyValue() must return \"true\"",
                     "true", definer.getPropertyValue());

        // 4. non‑existent resource -> should return "false"
        definer.setResource("nonexistent_resource_12345.xyz");
        assertEquals("When the resource does not exist, getPropertyValue() must return \"false\"",
                     "false", definer.getPropertyValue());
    }
}
