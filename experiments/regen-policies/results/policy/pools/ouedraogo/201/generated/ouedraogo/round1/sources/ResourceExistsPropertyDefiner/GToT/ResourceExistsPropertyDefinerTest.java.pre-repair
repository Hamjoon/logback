package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic getter / setter behaviour.</li>
 *   <li>Normal operation – resource found vs. not found.</li>
 *   <li>Edge cases – null, empty or whitespace‑only resource strings.</li>
 *   <li>Verification that the method returns {@code null} when the required
 *       {@code resource} property is not set (the class logs an error internally).</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created via their public
 * constructors or static factory methods as required by the assignment.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * Helper constant that points to a class file that is guaranteed to be on the
     * class‑path when the tests run – the {@code ResourceExistsPropertyDefiner}
     * class itself.
     */
    private static final String EXISTING_RESOURCE =
            "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class";

    /**
     * A resource name that is extremely unlikely to exist on the class‑path.
     */
    private static final String NON_EXISTING_RESOURCE = "this/does/not/exist/NoSuchFile.xyz";

    /**
     * Verify that {@code setResource} stores the value and {@code getResource}
     * returns the same value.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("my/resource.txt");
        assertEquals("my/resource.txt", definer.getResource());
    }

    /**
     * When the {@code resource} property is not set at all, {@code getPropertyValue}
     * must return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsNotSet() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        assertNull("Property value should be null when resource is not set", definer.getPropertyValue());
    }

    /**
     * When the {@code resource} property is set to an empty string, the method must
     * behave like the “not set” case and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsEmptyString() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("");
        assertNull("Property value should be null for empty resource string", definer.getPropertyValue());
    }

    /**
     * When the {@code resource} property consists only of whitespace characters,
     * the method must also return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsWhitespace() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("   \t  \n");
        assertNull("Property value should be null for whitespace‑only resource string", definer.getPropertyValue());
    }

    /**
     * Positive case – the resource exists on the class‑path. The method must return
     * the string {@code "true"}.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(EXISTING_RESOURCE);

        String result = definer.getPropertyValue();

        assertEquals("true", result);
    }

    /**
     * Negative case – the resource does **not** exist on the class‑path.
     * The method must return the string {@code "false"}.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(NON_EXISTING_RESOURCE);

        String result = definer.getPropertyValue();

        assertEquals("false", result);
    }

    /**
     * Directly verify the internal call to {@link Loader#getResourceBySelfClassLoader}
     * by using a known existing resource and confirming that the URL is non‑null.
     * This test is not strictly required for the public contract but serves as an
     * additional sanity check that the static helper works as expected in the
     * environment where the tests run.
     */
    @Test
    public void testLoaderFindsExistingResource() {
        // The same resource used in the positive test above.
        java.net.URL url = Loader.getResourceBySelfClassLoader(EXISTING_RESOURCE);
        assertNotNull("Loader should locate the existing resource", url);
    }

    /**
     * Directly verify that the loader returns {@code null} for a resource that does
     * not exist.
     */
    @Test
    public void testLoaderReturnsNullForMissingResource() {
        java.net.URL url = Loader.getResourceBySelfClassLoader(NON_EXISTING_RESOURCE);
        assertNull("Loader should return null for a missing resource", url);
    }
}
