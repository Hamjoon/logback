package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * Public methods of {@link ResourceExistsPropertyDefiner}:
     *
     * <ul>
     *   <li>String getResource()</li>
     *   <li>void setResource(String resource)</li>
     *   <li>String getPropertyValue()</li>
     * </ul>
     */

    /**
     * Basic test for the getter / setter pair.
     */
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String testResource = "some/resource.txt";
        definer.setResource(testResource);
        assertEquals("Getter should return the value that was set via setter",
                testResource, definer.getResource());
    }

    /**
     * Verify that {@code getPropertyValue()} returns "true" when the supplied
     * resource exists on the class‑path.  We use the class file of this test
     * class itself – it is guaranteed to be present.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        // The class file of this test class is a reliable existing resource.
        String existingResource = ResourceExistsPropertyDefinerTest.class.getName().replace('.', '/') + ".class";
        definer.setResource(existingResource);

        String result = definer.getPropertyValue();
        assertEquals("When the resource is found the property value must be \"true\"",
                "true", result);
    }

    /**
     * Verify that {@code getPropertyValue()} returns "false" when the supplied
     * resource does **not** exist on the class‑path.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String nonExistingResource = "this/does/not/exist/xyz-12345.resource";
        definer.setResource(nonExistingResource);

        String result = definer.getPropertyValue();
        assertEquals("When the resource cannot be found the property value must be \"false\"",
                "false", result);
    }

    /**
     * Edge case: the {@code resource} property is never set (null). The method
     * must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        // Do not call setResource – the internal field stays null.
        String result = definer.getPropertyValue();
        assertNull("If the resource property is null the method must return null", result);
    }

    /**
     * Edge case: the {@code resource} property is set to an empty string.
     * This is treated the same as a missing value – an error is logged and
     * {@code null} is returned.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsEmpty() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("");
        String result = definer.getPropertyValue();
        assertNull("Empty resource string should lead to a null return value", result);
    }

    /**
     * Edge case: the {@code resource} property contains only whitespace.
     * Whitespace is *not* considered empty by {@link OptionHelper#isNullOrEmpty},
     * therefore the lookup is performed. Because such a resource cannot exist,
     * the method must return "false".
     */
    @Test
    public void testGetPropertyValueWhenResourceIsWhitespace() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("   "); // three spaces
        String result = definer.getPropertyValue();
        assertEquals("Whitespace-only resource should be looked up and result in \"false\"",
                "false", result);
    }

    /**
     * Edge case: resource name starts with a leading slash.  The underlying
     * {@code Loader.getResourceBySelfClassLoader} expects a *relative* path,
     * therefore a leading slash should cause the lookup to fail and the method
     * to return "false".
     */
    @Test
    public void testGetPropertyValueWhenResourceHasLeadingSlash() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        // Use a known existing class but prepend a slash – this should NOT be found.
        String leadingSlashResource = "/" + ResourceExistsPropertyDefiner.class.getName().replace('.', '/') + ".class";
        definer.setResource(leadingSlashResource);
        String result = definer.getPropertyValue();
        assertEquals("Resource with leading slash should not be found, returning \"false\"",
                "false", result);
    }

    /**
     * Verify that {@code getPropertyValue()} correctly distinguishes between a
     * *null* return (error case) and the string values "true"/"false".
     * The method must never return any other string.
     */
    @Test
    public void testGetPropertyValueNeverReturnsUnexpectedString() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. Null / empty → null
        definer.setResource(null);
        assertNull(definer.getPropertyValue());

        definer.setResource("");
        assertNull(definer.getPropertyValue());

        // 2. Existing resource → "true"
        String existing = ResourceExistsPropertyDefiner.class.getName().replace('.', '/') + ".class";
        definer.setResource(existing);
        assertEquals("true", definer.getPropertyValue());

        // 3. Non‑existing resource → "false"
        definer.setResource("nonexistent.resource");
        assertEquals("false", definer.getPropertyValue());
    }
}
