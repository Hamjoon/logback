package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;

/**
 * Unit tests for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API methods signatures and basic behavior.</li>
 *   <li>Correct handling of null, empty and whitespace-only resource strings.</li>
 *   <li>Proper detection of existing and non‑existing resources on the classpath.</li>
 * </ul>
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * Helper method to obtain a resource that is guaranteed to exist on the
     * classpath (the class file of this test itself).
     *
     * @return a class‑path resource name that points to an existing file.
     */
    private String existingResourceName() {
        // Use the .class file of this test class – it is always on the classpath.
        String className = this.getClass().getName().replace('.', '/') + ".class";
        return className;
    }

    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String resource = "some/resource.txt";

        definer.setResource(resource);
        assertEquals("getResource should return the value set via setResource",
                resource, definer.getResource());
    }

    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String existing = existingResourceName();

        definer.setResource(existing);
        String value = definer.getPropertyValue();

        assertNotNull("Property value should not be null for a valid resource name", value);
        assertEquals("Property value should be \"true\" when the resource exists", "true", value);

        // Additional sanity check – the URL really exists via Loader.
        URL url = Loader.getResourceBySelfClassLoader(existing);
        assertNotNull("Loader must be able to locate the existing resource", url);
    }

    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String nonExisting = "com/non/existent/ResourceXYZ12345.class";

        definer.setResource(nonExisting);
        String value = definer.getPropertyValue();

        assertNotNull("Property value should not be null for a non‑existent resource name", value);
        assertEquals("Property value should be \"false\" when the resource does not exist", "false", value);
    }

    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(null);
        String value = definer.getPropertyValue();

        assertNull("Property value must be null when resource is null", value);
    }

    @Test
    public void testGetPropertyValueWhenResourceIsEmptyString() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("");
        String value = definer.getPropertyValue();

        assertNull("Property value must be null when resource is empty", value);
    }

    @Test
    public void testGetPropertyValueWhenResourceIsAllSpaces() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("   \t  ");
        String value = definer.getPropertyValue();

        assertNull("Property value must be null when resource contains only whitespace", value);
    }
}
