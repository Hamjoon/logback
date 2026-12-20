package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * Helper that creates a fresh instance for each test.
     */
    private ResourceExistsPropertyDefiner newDefiner() {
        return new ResourceExistsPropertyDefiner();
    }

    /**
     * When the {@code resource} property is never set the method must return {@code null}
     * and log an error. The exact error message is part of the contract, therefore we
     * verify the returned value and (optionally) that {@code addError} was invoked
     * (the default implementation stores the message in the internal status manager).
     */
    @Test
    public void testGetPropertyValueWhenResourceNotSet() {
        ResourceExistsPropertyDefiner definer = newDefiner();

        // No call to setResource()
        String value = definer.getPropertyValue();

        assertNull("Expected null when resource property is not set", value);
    }

    /**
     * Empty string is treated the same as a missing property.
     */
    @Test
    public void testGetPropertyValueWhenResourceEmpty() {
        ResourceExistsPropertyDefiner definer = newDefiner();
        definer.setResource("");

        String value = definer.getPropertyValue();

        assertNull("Expected null when resource property is empty", value);
    }

    /**
     * A string that contains only whitespace characters must also be considered
     * invalid and lead to {@code null} return value.
     */
    @Test
    public void testGetPropertyValueWhenResourceBlank() {
        ResourceExistsPropertyDefiner definer = newDefiner();
        definer.setResource("   \t  ");

        String value = definer.getPropertyValue();

        assertNull("Expected null when resource property is blank", value);
    }

    /**
     * A resource that is known to be present on the class‑path must cause the
     * method to return the string {@code "true"}.
     *
     * The class {@code java.lang.String} is always present in the bootstrap
     * class loader, therefore the corresponding class file resource
     * {@code java/lang/String.class} is guaranteed to exist.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = newDefiner();

        // Use a guaranteed‑existing resource
        definer.setResource("java/lang/String.class");

        String value = definer.getPropertyValue();

        assertEquals("true", value);
    }

    /**
     * A resource that cannot be found on the class‑path must result in the
     * string {@code "false"}.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = newDefiner();

        // Choose a highly unlikely name to avoid accidental matches
        definer.setResource("this/does/not/exist/XYZ12345.resource");

        String value = definer.getPropertyValue();

        assertEquals("false", value);
    }

    /**
     * Verify that the {@code booleanAsStr} helper from the superclass produces
     * the expected textual representation. This is an indirect test that the
     * {@code getPropertyValue} implementation uses it correctly.
     */
    @Test
    public void testBooleanAsStrHelper() {
        // The method is protected static in the superclass, but accessible through
        // the concrete class because it is inherited.
        assertEquals("true", ResourceExistsPropertyDefiner.booleanAsStr(true));
        assertEquals("false", ResourceExistsPropertyDefiner.booleanAsStr(false));
    }

    /**
     * Ensure that {@code setResource} correctly stores the value that can be
     * retrieved via {@code getResource}. This is a simple getter/setter sanity
     * check.
     */
    @Test
    public void testGetterSetterRoundTrip() {
        ResourceExistsPropertyDefiner definer = newDefiner();
        String expected = "some/resource.txt";

        definer.setResource(expected);
        assertEquals(expected, definer.getResource());
    }
}
