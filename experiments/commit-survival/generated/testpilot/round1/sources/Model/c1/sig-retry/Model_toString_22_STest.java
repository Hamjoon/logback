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
        // Create a concrete instance of Model via an anonymous subclass.
        Model model = new Model() {
            // No additional behaviour; we rely on the default implementation.
        };

        // Invoke the method under test.
        String result = model.toString();

        // The result must not be null.
        assertNotNull("Model.toString() returned null", result);

        // The result should follow the format produced by Model#toString():
        // a bracketed list of properties, e.g. "[tag=null, bodyText=null, id=12345]".
        // Verify that it starts with '[' and ends with ']'.
        assertThat("Model.toString() should be bracketed",
                result, Matchers.allOf(Matchers.startsWith("["), Matchers.endsWith("]")));

        // Verify that the string contains at least one key/value pair (e.g., "id=").
        assertThat("Model.toString() should contain a property",
                result, Matchers.containsString("id="));

        // Calling toString repeatedly should yield the same value (idempotent).
        assertEquals("Model.toString() should be idempotent",
                result, model.toString());
    }
}
