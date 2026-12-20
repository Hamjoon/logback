package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;

/**
 * Comprehensive unit tests for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code resource} property.</li>
 *   <li>Successful lookup of an existing resource on the class‑path.</li>
 *   <li>Negative lookup when the resource does not exist.</li>
 *   <li>Behaviour when the {@code resource} property is null, empty or blank
 *       – an error must be recorded and {@code null} returned.</li>
 *   <li>Verification that the error message is exactly the one defined in the
 *       source code.</li>
 * </ul>
 *
 * No mocking frameworks are used; a tiny concrete subclass is created only
 * to capture calls to {@code addError(String)} which is defined in the
 * {@link ContextAwareBase} super‑class.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * Small concrete subclass that records the last error message passed to
     * {@link ContextAwareBase#addError(String)}.  This allows us to assert that
     * the correct error is emitted without needing to inspect the internal
     * {@link ch.qos.logback.core.status.StatusManager}.
     */
    private static class TestableResourceExistsPropertyDefiner extends ResourceExistsPropertyDefiner {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            lastErrorMessage = msg;
            // still delegate to the original implementation so the status manager
            // behaviour is unchanged (useful for debugging)
            super.addError(msg);
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Verify that the setter and getter for the {@code resource} property work
     * as expected.
     */
    @Test
    public void testSetAndGetResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        String resource = "some/resource.txt";
        definer.setResource(resource);
        assertEquals("Getter should return the value set by the setter", resource, definer.getResource());
    }

    /**
     * When the {@code resource} property is not set at all, {@code getPropertyValue}
     * must return {@code null} and record an error with the exact message defined
     * in the source.
     */
    @Test
    public void testGetPropertyValueWithoutResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();

        // No call to setResource – property is null
        String result = definer.getPropertyValue();

        assertNull("Result must be null when resource property is unset", result);
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * When the {@code resource} property is an empty string, behaviour is the
     * same as when it is {@code null}.
     */
    @Test
    public void testGetPropertyValueWithEmptyResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("");

        String result = definer.getPropertyValue();

        assertNull("Result must be null for an empty resource string", result);
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * When the {@code resource} property consists only of whitespace characters,
     * {@link OptionHelper#isNullOrEmptyOrAllSpaces(String)} treats it as invalid.
     */
    @Test
    public void testGetPropertyValueWithBlankResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("   \t\n  ");

        String result = definer.getPropertyValue();

        assertNull("Result must be null for a blank resource string", result);
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * A known class‑file that is always present on the JVM class‑path.  Using
     * the fully‑qualified resource name (with slashes) guarantees that the
     * lookup succeeds on any platform.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();

        // The class file for java.lang.Object is guaranteed to be on the class‑path.
        String existingResource = "java/lang/Object.class";
        definer.setResource(existingResource);

        String result = definer.getPropertyValue();

        assertEquals("When the resource exists, the property value must be \"true\"",
                "true", result);

        // Sanity check – the underlying Loader really found a URL.
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("Loader must be able to locate the known resource", url);
    }

    /**
     * A deliberately non‑existent resource.  The result should be the string
     * {@code "false"}.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();

        String nonExistingResource = "this/does/not/exist_12345.xyz";
        definer.setResource(nonExistingResource);

        String result = definer.getPropertyValue();

        assertEquals("When the resource does not exist, the property value must be \"false\"",
                "false", result);
    }

    /**
     * Directly tests the static helper {@link PropertyDefinerBase#booleanAsStr(boolean)}.
     * This method is protected, but we can reach it through the subclass because it
     * inherits the static method.
     */
    @Test
    public void testBooleanAsStrHelper() {
        // The method is static; we can call it via the superclass name.
        String trueStr = PropertyDefinerBase.booleanAsStr(true);
        String falseStr = PropertyDefinerBase.booleanAsStr(false);

        assertEquals("booleanAsStr(true) must return \"true\"", "true", trueStr);
        assertEquals("booleanAsStr(false) must return \"false\"", "false", falseStr);
    }
}
