package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic getter / setter behaviour</li>
 *   <li>normal operation when the resource is present on the class‑path</li>
 *   <li>normal operation when the resource is absent</li>
 *   <li>error handling when the {@code resource} property is not set or empty</li>
 *   <li>edge cases such as whitespace‑only resource strings</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real
 * {@link ResourceExistsPropertyDefiner} objects and rely on the actual
 * implementations of {@link Loader} and {@link OptionHelper}.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * Verify that {@code setResource()} stores the value and {@code getResource()}
     * returns exactly the same string.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String testResource = "some/resource.txt";

        definer.setResource(testResource);
        assertEquals("The getter should return the value set by the setter",
                testResource, definer.getResource());
    }

    /**
     * When the {@code resource} property is never set, {@code getPropertyValue()}
     * must return {@code null} and log an error. The test checks only the return
     * value (the error is recorded via {@code addError()}, which is part of the
     * inherited {@code ContextAwareBase} implementation).
     */
    @Test
    public void testGetPropertyValueWhenResourceNotSet() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // No call to setResource()
        assertNull("If the resource property is not set, getPropertyValue() should return null",
                definer.getPropertyValue());
    }

    /**
     * An empty string (or {@code null}) for the resource property is treated as
     * “not set”. The method should behave exactly as in the previous test.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsEmpty() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        definer.setResource("");
        assertNull("Empty resource string should be considered not set", definer.getPropertyValue());

        definer.setResource(null);
        assertNull("Null resource string should be considered not set", definer.getPropertyValue());
    }

    /**
     * A whitespace‑only string is *not* considered empty by {@link OptionHelper},
     * therefore the loader is invoked. As there is no such resource on the
     * class‑path, the result must be “false”.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsWhitespaceOnly() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        definer.setResource("   ");
        assertEquals("A whitespace‑only resource name is not empty; loader will not find it",
                "false", definer.getPropertyValue());
    }

    /**
     * Verify the happy path – a known class‑path resource is found.
     * The JDK class {@code java/lang/String.class} is guaranteed to be on the
     * system class‑path, so {@code Loader.getResourceBySelfClassLoader()} must
     * return a non‑null URL and the property value will be “true”.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // A resource that is definitely present on the class‑path
        String existentResource = "java/lang/String.class";
        definer.setResource(existentResource);

        String value = definer.getPropertyValue();
        assertEquals("Existing resource should yield \"true\"", "true", value);
    }

    /**
     * Verify the negative path – a resource that does not exist on the
     * class‑path yields “false”.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        String nonexistent = "this/does/not/exist_12345.xyz";
        definer.setResource(nonexistent);

        String value = definer.getPropertyValue();
        assertEquals("Non‑existent resource should yield \"false\"", "false", value);
    }

    /**
     * Edge case: resource name beginning with a leading slash. The
     * {@link Loader#getResourceBySelfClassLoader(String)} method expects a
     * “resource name” without a leading '/' (the same contract as
     * {@code ClassLoader#getResource}). Supplying a leading slash therefore
     * results in a lookup failure and the method should return “false”.
     */
    @Test
    public void testGetPropertyValueWithLeadingSlash() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // The same class as before but with a leading slash – lookup should fail
        String resourceWithSlash = "/java/lang/String.class";
        definer.setResource(resourceWithSlash);

        String value = definer.getPropertyValue();
        assertEquals("Resource name with leading slash should not be found", "false", value);
    }
}
