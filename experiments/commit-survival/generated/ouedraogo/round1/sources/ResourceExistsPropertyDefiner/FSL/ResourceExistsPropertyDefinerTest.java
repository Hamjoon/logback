package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * Verify that the setter and getter for the {@code resource} property work as expected.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String resourceName = "some/resource.txt";

        definer.setResource(resourceName);
        assertEquals("Getter should return the value set by the setter", resourceName, definer.getResource());
    }

    /**
     * When the {@code resource} property is {@code null} or empty,
     * {@link ResourceExistsPropertyDefiner#getPropertyValue()} must return {@code null}.
     * The method also logs an error, but we only assert the returned value here
     * (verifying the log output would require a concrete {@code Context} implementation,
     * which is outside the scope of these unit tests).
     */
    @Test
    public void testGetPropertyValueWhenResourceNotSetOrEmpty() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // case 1: resource is null
        definer.setResource(null);
        assertNull("When resource is null, getPropertyValue() should return null", definer.getPropertyValue());

        // case 2: resource is an empty string
        definer.setResource("");
        assertNull("When resource is empty, getPropertyValue() should return null", definer.getPropertyValue());
    }

    /**
     * The method must return {@code "false"} when the supplied resource cannot be found on the classpath.
     */
    @Test
    public void testGetPropertyValueWhenResourceMissing() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Use a highly unlikely resource name to guarantee a miss.
        String missingResource = "this/resource/does/not/exist_1234567890.xyz";
        definer.setResource(missingResource);

        String result = definer.getPropertyValue();
        assertEquals("When the resource is missing, property value should be \"false\"", "false", result);
    }

    /**
     * The method must return {@code "true"} when the supplied resource is present on the classpath.
     * We use a known JDK class file as the resource: {@code java/lang/Object.class}.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // A class file that is guaranteed to be on the system classpath.
        String existingResource = "java/lang/Object.class";
        definer.setResource(existingResource);

        // Sanity‑check that the Loader can indeed locate the resource.
        // This is not part of the public contract of the class under test,
        // but it protects us from a false positive in case the class loader behaves unexpectedly.
        assertNotNull("Sanity check: Loader must find java/lang/Object.class on the classpath",
                Loader.getResourceBySelfClassLoader(existingResource));

        String result = definer.getPropertyValue();
        assertEquals("When the resource exists, property value should be \"true\"", "true", result);
    }
}
