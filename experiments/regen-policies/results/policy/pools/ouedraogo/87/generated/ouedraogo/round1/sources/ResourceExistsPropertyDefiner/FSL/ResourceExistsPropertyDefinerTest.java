package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * Verify that the getter and setter for the {@code resource} property work as expected.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String resourceName = "some/resource/name.txt";

        // initially null
        assertNull(definer.getResource());

        // set and retrieve
        definer.setResource(resourceName);
        assertEquals(resourceName, definer.getResource());
    }

    /**
     * When the {@code resource} property is {@code null}, empty or consists only of spaces,
     * {@link ResourceExistsPropertyDefiner#getPropertyValue()} must return {@code null}
     * and log an error (the error is not inspected here – we only verify the return value).
     */
    @Test
    public void testGetPropertyValueWhenResourceIsMissingOrBlank() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // null
        definer.setResource(null);
        assertNull("Expected null when resource is null", definer.getPropertyValue());

        // empty string
        definer.setResource("");
        assertNull("Expected null when resource is empty", definer.getPropertyValue());

        // only spaces
        definer.setResource("   \t  ");
        assertNull("Expected null when resource contains only whitespace", definer.getPropertyValue());
    }

    /**
     * The class file of this test class is guaranteed to be present on the classpath.
     * We use its fully‑qualified resource name to test the "resource exists" branch.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Build a resource name that points to this class file.
        // The class loader uses '/' as separator and the ".class" suffix.
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";

        // sanity check – the resource really exists via Loader
        assertNotNull("Sanity check – the test class resource must be found",
                Loader.getResourceBySelfClassLoader(existingResource));

        definer.setResource(existingResource);
        String value = definer.getPropertyValue();

        assertEquals("When the resource exists the property value must be \"true\"",
                "true", value);
    }

    /**
     * Use a deliberately bogus resource name that cannot be found on the classpath.
     * The method should return the string {@code "false"}.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Choose a name that is extremely unlikely to exist.
        String nonExistingResource = "this/does/not/exist/hopefully/xyz12345.resource";

        // sanity check – the resource must NOT be found via Loader
        assertNull("Sanity check – the bogus resource must NOT be found",
                Loader.getResourceBySelfClassLoader(nonExistingResource));

        definer.setResource(nonExistingResource);
        String value = definer.getPropertyValue();

        assertEquals("When the resource does not exist the property value must be \"false\"",
                "false", value);
    }

    /**
     * Verify that {@code getPropertyValue()} returns the correct string representation
     * for both boolean outcomes using the helper method from the base class.
     */
    @Test
    public void testBooleanAsStringHelper() {
        // The helper method is protected static in PropertyDefinerBase, but we can
        // reach it via the subclass because it inherits the method.
        // We simply ensure that the conversion matches the expected literals.
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }
}
