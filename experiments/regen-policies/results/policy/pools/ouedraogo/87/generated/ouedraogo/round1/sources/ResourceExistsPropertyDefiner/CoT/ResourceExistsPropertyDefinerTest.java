package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    private ResourceExistsPropertyDefiner definer;

    @Before
    public void setUp() {
        definer = new ResourceExistsPropertyDefiner();
    }

    /**
     * Verify that the setter and getter for the {@code resource} property work correctly.
     */
    @Test
    public void testSetAndGetResource() {
        String resource = "some/resource.txt";
        definer.setResource(resource);
        assertEquals("Getter should return the value set by the setter", resource, definer.getResource());
    }

    /**
     * When the resource exists on the class‑path, {@code getPropertyValue()} must return the
     * string {@code "true"}.
     *
     * The JDK class {@code java/lang/String.class} is guaranteed to be on the class‑path,
     * therefore it is a reliable existing resource.
     */
    @Test
    public void testGetPropertyValueResourceExists() {
        // Use a known class file that is always present.
        String existingResource = "java/lang/String.class";
        definer.setResource(existingResource);

        String result = definer.getPropertyValue();

        assertNotNull("Result must not be null for a valid resource", result);
        assertEquals("When the resource exists, the property value must be \"true\"",
                "true", result);
    }

    /**
     * When the resource cannot be found, {@code getPropertyValue()} must return {@code "false"}.
     */
    @Test
    public void testGetPropertyValueResourceDoesNotExist() {
        String nonExistingResource = "this/resource/does/not/exist.xyz";
        definer.setResource(nonExistingResource);

        String result = definer.getPropertyValue();

        assertNotNull("Result must not be null when the resource is missing", result);
        assertEquals("When the resource does not exist, the property value must be \"false\"",
                "false", result);
    }

    /**
     * If the {@code resource} property is {@code null}, the method should log an error and
     * return {@code null}.
     */
    @Test
    public void testGetPropertyValueNullResource() {
        // Do not set any resource – the default is null.
        String result = definer.getPropertyValue();
        assertNull("Result must be null when the resource property is not set", result);
    }

    /**
     * If the {@code resource} property is an empty string, the method should log an error and
     * return {@code null}.
     */
    @Test
    public void testGetPropertyValueEmptyResource() {
        definer.setResource("");
        String result = definer.getPropertyValue();
        assertNull("Result must be null for an empty resource string", result);
    }

    /**
     * If the {@code resource} property consists solely of whitespace characters,
     * the method should log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueAllSpacesResource() {
        definer.setResource("   \t  \n");
        String result = definer.getPropertyValue();
        assertNull("Result must be null for a resource string that is only whitespace", result);
    }

    /**
     * Edge case: a resource string that contains leading/trailing spaces but also a valid
     * path. {@code OptionHelper.isNullOrEmptyOrAllSpaces} treats this as a non‑empty value,
     * therefore the loader will be invoked with the exact string (including spaces). The
     * lookup will fail, and the method should return {@code "false"}.
     */
    @Test
    public void testGetPropertyValueResourceWithSpacesAround() {
        String resourceWithSpaces = "  java/lang/String.class  ";
        definer.setResource(resourceWithSpaces);
        String result = definer.getPropertyValue();

        assertNotNull("Result must not be null even when the resource string has surrounding spaces", result);
        assertEquals("A malformed resource name should lead to \"false\"", "false", result);
    }

    /**
     * Directly test the private helper {@code booleanAsStr} via the public API.
     * When the loader returns {@code null}, the boolean expression is {@code false}
     * and the method must return the literal string {@code "false"}.
     */
    @Test
    public void testBooleanAsStrReturnedValueForNullUrl() {
        // Use a guaranteed missing resource.
        definer.setResource("com/does/not/Exist.resource");
        String result = definer.getPropertyValue();
        assertEquals("false", result);
    }

    /**
     * Directly test the private helper {@code booleanAsStr} via the public API.
     * When the loader returns a non‑null URL, the boolean expression is {@code true}
     * and the method must return the literal string {@code "true"}.
     */
    @Test
    public void testBooleanAsStrReturnedValueForNonNullUrl() {
        // Use a known existing resource.
        definer.setResource("java/lang/String.class");
        String result = definer.getPropertyValue();
        assertEquals("true", result);
    }
}
