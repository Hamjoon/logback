package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Model#toString()} implementation.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned string is never {@code null} or empty.</li>
 *   <li>The string contains the simple class name {@code "Model"} (a reasonable
 *       expectation for a default {@code toString()} implementation in this
 *       library).</li>
 *   <li>Multiple invocations of {@code toString()} on the same instance return
 *       an identical result (i.e., the method is deterministic).</li>
 * </ul>
 */
public class Model_toString_22_STest {

    @Test
    public void testToString() {
        // Model is not abstract in the current Logback version, but if it ever
        // becomes abstract we can still instantiate an anonymous subclass.
        Model model = new Model() {};

        // First invocation
        String first = model.toString();

        // Basic sanity checks
        assertNotNull("toString() must not return null", first);
        assertThat("toString() must not be empty", first, Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("toString() should contain the simple class name",
                first, Matchers.containsString(Model.class.getSimpleName()));

        // Second invocation – should be identical to the first
        String second = model.toString();
        assertEquals("toString() should be deterministic and return the same value on repeated calls",
                first, second);
    }
}
