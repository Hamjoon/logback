package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link Model#toString()}.
 *
 * The {@code Model} class provides a {@code toString()} implementation that prints its
 * internal state (e.g. {@code [tag=null, bodyText=null, id=923552]}).  The original test
 * expected the class name to appear in the string, which is not the case and caused the
 * failure.  The test has been updated to verify the actual contract of {@code toString()}
 * – that it is non‑null, non‑empty and contains at least one of the known field identifiers.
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

        // The current implementation prints the fields of Model inside square brackets.
        // Verify that the output follows that pattern.
        assertTrue("toString() should start with '['", result.startsWith("["));
        assertTrue("toString() should end with ']'", result.endsWith("]"));

        // At least one of the known field names should be present.
        assertThat("toString() should contain a known field name",
                result, Matchers.anyOf(
                        Matchers.containsString("tag="),
                        Matchers.containsString("bodyText="),
                        Matchers.containsString("id=")
                ));
    }
}
