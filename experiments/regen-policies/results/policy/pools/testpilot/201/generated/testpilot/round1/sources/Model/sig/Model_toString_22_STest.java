package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link Model#toString()}.
 */
public class Model_toString_22_STest {

    @Test
    public void testToString() {
        // Create an anonymous concrete instance of the (possibly abstract) Model class.
        Model model = new Model() {
            // No additional behaviour needed for this test.
        };

        // Invoke the method under test.
        String result = model.toString();

        // Basic sanity checks: the result should not be null or empty.
        assertNotNull("toString() returned null", result);
        assertFalse("toString() returned an empty string", result.isEmpty());

        // The default implementation (or a typical override) should contain the simple class name.
        // This makes the test robust even if the exact format changes, as long as the class name is present.
        assertThat("toString() should contain the class name 'Model'",
                result, Matchers.containsString("Model"));
    }
}
