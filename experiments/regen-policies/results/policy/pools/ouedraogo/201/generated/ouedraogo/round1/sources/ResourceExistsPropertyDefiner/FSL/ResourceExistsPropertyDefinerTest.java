package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * Helper that creates a fresh instance and invokes {@code getPropertyValue()}
     * after setting the supplied resource string.
     */
    private String evaluate(String resource) {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(resource);
        return definer.getPropertyValue();
    }

    /* -------------------------------------------------------------
     *  Tests for the “null / empty / blank” guard logic
     * ------------------------------------------------------------- */

    @Test
    public void whenResourceIsNull_thenGetPropertyValueReturnsNull() {
        assertNull("Null resource should yield null", evaluate(null));
    }

    @Test
    public void whenResourceIsEmptyString_thenGetPropertyValueReturnsNull() {
        assertNull("Empty string resource should yield null", evaluate(""));
    }

    @Test
    public void whenResourceIsOnlySpaces_thenGetPropertyValueReturnsNull() {
        assertNull("All‑space resource should yield null", evaluate("   "));
    }

    /* -------------------------------------------------------------
     *  Tests for existing resources on the class‑path
     * ------------------------------------------------------------- */

    /**
     * The class file of this test class itself is guaranteed to be on the
     * class‑path.  Using its binary name converted to a resource path gives us a
     * reliable existing resource.
     */
    @Test
    public void whenResourceExistsOnClassPath_thenGetPropertyValueIsTrue() {
        // Build the resource name: "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class"
        String existingResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/')
                + ".class";

        // Sanity‑check that the Loader can indeed locate the resource
        assertNotNull("Sanity check – Loader must find the class file",
                Loader.getResourceBySelfClassLoader(existingResource));

        // The definer should now return "true"
        assertEquals("true", evaluate(existingResource));
    }

    /**
     * A standard JDK class (e.g. java.lang.String) is also present on the
     * class‑path as a .class file, therefore it can be used as a positive case.
     */
    @Test
    public void whenJdkClassResourceExists_thenGetPropertyValueIsTrue() {
        String jdkResource = "java/lang/String.class";
        assertNotNull("Sanity check – JDK class resource must be found",
                Loader.getResourceBySelfClassLoader(jdkResource));

        assertEquals("true", evaluate(jdkResource));
    }

    /* -------------------------------------------------------------
     *  Tests for non‑existent resources
     * ------------------------------------------------------------- */

    @Test
    public void whenResourceDoesNotExist_thenGetPropertyValueIsFalse() {
        String missing = "this/does/not/exist-XYZ-12345.txt";
        // Ensure the Loader really cannot find it
        assertNull("Sanity check – missing resource must not be found",
                Loader.getResourceBySelfClassLoader(missing));

        assertEquals("false", evaluate(missing));
    }

    @Test
    public void whenResourcePathIsMalformed_thenGetPropertyValueIsFalse() {
        // A path that is syntactically valid but highly unlikely to exist
        String weird = "///???///invalid///resource///";
        assertNull("Sanity check – malformed resource must not be found",
                Loader.getResourceBySelfClassLoader(weird));

        assertEquals("false", evaluate(weird));
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks for the setter/getter pair
     * ------------------------------------------------------------- */

    @Test
    public void setResourceAndGetResourceRoundTrip() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String sample = "sample/resource.txt";
        definer.setResource(sample);
        assertEquals(sample, definer.getResource());
    }
}
