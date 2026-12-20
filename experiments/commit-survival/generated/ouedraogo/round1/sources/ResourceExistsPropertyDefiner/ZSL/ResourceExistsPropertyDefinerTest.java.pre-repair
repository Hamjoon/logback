package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ResourceExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the {@code resource} property is not set (null or empty).</li>
 *   <li>Behaviour when the resource exists on the class‑path.</li>
 *   <li>Behaviour when the resource does **not** exist on the class‑path.</li>
 * </ul>
 *
 * The class under test extends {@link PropertyDefinerBase} which in turn
 * extends {@link ContextAwareBase}.  To verify that the appropriate error
 * message is logged we use a Mockito <em>spy</em> on the concrete
 * {@code ResourceExistsPropertyDefiner} instance and verify that the
 * {@code addError(String)} method is invoked with the expected text.
 *
 * No additional external libraries are used besides JUnit 4 and Mockito,
 * both of which are already imported in the template.
 */
public class ResourceExistsPropertyDefinerTest {

    /**
     * When {@code resource} is {@code null} the definer must log an error
     * and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        // Create a spy so we can verify that addError(..) is called.
        ResourceExistsPropertyDefiner definer = Mockito.spy(new ResourceExistsPropertyDefiner());

        // Do NOT call setResource – leave it as null.
        String result = definer.getPropertyValue();

        // Expect null because the property is missing.
        assertNull("Result should be null when resource is not set", result);

        // Verify that the exact error message was added.
        Mockito.verify(definer).addError("The \"resource\" property must be set.");
    }

    /**
     * When {@code resource} is an empty string the behaviour is the same as
     * for {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenResourceIsEmpty() {
        ResourceExistsPropertyDefiner definer = Mockito.spy(new ResourceExistsPropertyDefiner());

        // Explicitly set an empty string.
        definer.setResource("");

        String result = definer.getPropertyValue();

        assertNull("Result should be null when resource is empty", result);
        Mockito.verify(definer).addError("The \"resource\" property must be set.");
    }

    /**
     * Verify that a known resource on the class‑path yields a value of "true".
     * The test uses the class file of {@link ResourceExistsPropertyDefiner}
     * itself, which is guaranteed to be present.
     */
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Build the resource name for the current class file.
        // Example: "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class"
        String classResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/') + ".class";

        definer.setResource(classResource);

        String result = definer.getPropertyValue();

        assertEquals("When the resource exists the property value must be \"true\"",
                "true", result);
    }

    /**
     * Verify that a non‑existent resource yields a value of "false".
     * The chosen name is highly unlikely to be present on any class‑path.
     */
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Use a deliberately bogus resource name.
        String bogusResource = "this/does/not/exist_12345_67890.xyz";

        definer.setResource(bogusResource);

        String result = definer.getPropertyValue();

        assertEquals("When the resource does not exist the property value must be \"false\"",
                "false", result);
    }

    /**
     * Additional sanity check: when a valid resource is supplied the definer
     * must **not** log an error.  We reuse the spy technique to ensure that
     * {@code addError} is never invoked.
     */
    @Test
    public void testNoErrorLoggedWhenResourceExists() {
        ResourceExistsPropertyDefiner real = new ResourceExistsPropertyDefiner();
        ResourceExistsPropertyDefiner definer = Mockito.spy(real);

        String classResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/') + ".class";

        definer.setResource(classResource);
        String result = definer.getPropertyValue();

        assertEquals("true", result);
        // Verify that addError was never called for a successful lookup.
        Mockito.verify(definer, Mockito.never()).addError(Mockito.anyString());
    }
}
