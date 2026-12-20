package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter for the {@code resource} property.</li>
 *   <li>Behaviour of {@code getPropertyValue()} when the resource is
 *       <ul>
 *         <li>not set / null</li>
 *         <li>empty</li>
 *         <li>blank (all spaces)</li>
 *         <li>present on the class‑path</li>
 *         <li>absent from the class‑path</li>
 *       </ul>
 *   </li>
 *   <li>Correct conversion of boolean values to the strings {@code "true"} and {@code "false"} via the
 *       protected static helper {@code PropertyDefinerBase.booleanAsStr}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a small concrete subclass is created
 * that overrides {@code addError(String)} to capture error messages.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * A concrete testable subclass that records any error messages passed to
     * {@code addError(String)}. This avoids the need for a full Logback context
     * or status manager while still exercising the error‑handling path.
     */
    private static class TestableResourceExistsPropertyDefiner extends ResourceExistsPropertyDefiner {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            // Record the message for later verification.
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void testGetSetResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        String resourceName = "some/resource.txt";

        definer.setResource(resourceName);
        assertEquals("Getter should return the value set via setter", resourceName, definer.getResource());
        // No error should have been recorded.
        assertTrue("No errors should be recorded for a normal set/get", definer.getErrorMessages().isEmpty());
    }

    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        // Do NOT call setResource – leave it null.
        String value = definer.getPropertyValue();

        assertNull("When resource is null, getPropertyValue must return null", value);
        assertEquals("Exactly one error message should be recorded",
                1, definer.getErrorMessages().size());
        assertEquals("The error message must explain the missing resource property",
                "The \"resource\" property must be set.", definer.getErrorMessages().get(0));
    }

    @Test
    public void testGetPropertyValueWhenResourceIsEmptyString() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("");
        String value = definer.getPropertyValue();

        assertNull("When resource is empty, getPropertyValue must return null", value);
        assertEquals(1, definer.getErrorMessages().size());
        assertEquals("The \"resource\" property must be set.", definer.getErrorMessages().get(0));
    }

    @Test
    public void testGetPropertyValueWhenResourceIsBlankString() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("   \t");
        String value = definer.getPropertyValue();

        assertNull("When resource is blank (only spaces/tabs), getPropertyValue must return null", value);
        assertEquals(1, definer.getErrorMessages().size());
        assertEquals("The \"resource\" property must be set.", definer.getErrorMessages().get(0));
    }

    @Test
    public void testGetPropertyValueWhenResourceExists() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        // A core JDK class is always present on the classpath.
        String existingResource = "java/lang/String.class";

        definer.setResource(existingResource);
        String value = definer.getPropertyValue();

        assertEquals("Resource present on classpath should yield \"true\"", "true", value);
        // No error should be recorded.
        assertTrue(definer.getErrorMessages().isEmpty());

        // Additional sanity check: the Loader really can locate the resource.
        // (Not required for the class under test but helpful for confidence.)
        assertNotNull("Loader should locate the given existing resource",
                Loader.getResourceBySelfClassLoader(existingResource));
    }

    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        String nonExistingResource = "this/does/not/exist-12345.xyz";

        definer.setResource(nonExistingResource);
        String value = definer.getPropertyValue();

        assertEquals("Missing resource should yield \"false\"", "false", value);
        // No error should be recorded because the property itself is valid.
        assertTrue(definer.getErrorMessages().isEmpty());

        // Verify that Loader indeed returns null for the bogus resource.
        assertNull("Loader should return null for a non‑existent resource",
                Loader.getResourceBySelfClassLoader(nonExistingResource));
    }

    @Test
    public void testBooleanAsStrUtility() {
        // The helper is protected static; we can access it via a subclass.
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }
}
