package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic getter / setter behaviour</li>
 *   <li>error handling when the {@code resource} property is not set or empty</li>
 *   <li>positive case – a known resource that is present on the class‑path</li>
 *   <li>negative case – a resource that is guaranteed not to exist</li>
 * </ul>
 *
 * No external mocking frameworks are used; all objects are real instances
 * created through their public constructors or factory methods as required by the
 * assignment constraints.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * Simple sanity check for the {@code setResource}/{@code getResource}
     * pair.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expected = "some/resource.txt";

        definer.setResource(expected);
        assertEquals("Getter should return the value supplied to the setter",
                expected, definer.getResource());
    }

    /**
     * When the {@code resource} property is {@code null}, {@code getPropertyValue}
     * must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        // deliberately do NOT call setResource – the internal field stays null
        assertNull("getPropertyValue should return null when resource is not set",
                definer.getPropertyValue());
    }

    /**
     * When the {@code resource} property is an empty string, the behaviour is the
     * same as for {@code null}: an error is logged and {@code null} is returned.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsEmpty() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("");
        assertNull("getPropertyValue should return null when resource is empty",
                definer.getPropertyValue());
    }

    /**
     * Positive test – a resource that is known to exist on the JVM's class‑path.
     * The class file for {@code java.lang.String} is always available, therefore
     * the resource name {@code "java/lang/String.class"} must be found.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // This resource is guaranteed to be present.
        String existentResource = "java/lang/String.class";
        definer.setResource(existentResource);

        // Verify that the loader can locate it (sanity check for the test itself)
        assertNotNull("Sanity check: the resource must be found by Loader",
                Loader.getResourceBySelfClassLoader(existentResource));

        // The property value must be the string "true".
        assertEquals("When the resource exists the property value must be \"true\"",
                "true", definer.getPropertyValue());
    }

    /**
     * Negative test – a resource that almost certainly does **not** exist.
     * The chosen name is highly unlikely to be present in any class‑path.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        String nonExistentResource = "this/resource/does/not/exist-12345.xyz";
        definer.setResource(nonExistentResource);

        // Ensure the loader really cannot find it (helps to guarantee test reliability)
        assertNull("Sanity check: the resource must NOT be found by Loader",
                Loader.getResourceBySelfClassLoader(nonExistentResource));

        // The property value must be the string "false".
        assertEquals("When the resource does not exist the property value must be \"false\"",
                "false", definer.getPropertyValue());
    }
}
