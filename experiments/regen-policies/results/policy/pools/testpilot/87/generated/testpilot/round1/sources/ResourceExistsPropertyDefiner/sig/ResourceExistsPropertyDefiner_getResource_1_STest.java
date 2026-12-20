package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_STest {

    @Test
    public void testGetResource() {
        // Create the definer instance
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. When no resource has been set, the getter should return null
        assertNull("Resource should be null before it is set", definer.getResource());

        // 2. Set a resource and verify that the getter returns exactly what was set
        String expectedResource = "some/path/to/resource.txt";
        definer.setResource(expectedResource);
        assertEquals("Getter should return the resource that was set", expectedResource, definer.getResource());

        // 3. Re‑invoke the getter to ensure the value is stable
        assertEquals("Subsequent calls to getResource() should return the same value", expectedResource, definer.getResource());
    }
}
