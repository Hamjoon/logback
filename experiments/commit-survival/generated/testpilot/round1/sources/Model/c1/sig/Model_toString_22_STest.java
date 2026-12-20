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

        // The result should contain the simple class name of Model.
        assertThat("Model.toString() should contain the class name",
                result, Matchers.containsString(Model.class.getSimpleName()));

        // Calling toString repeatedly should yield the same value (idempotent).
        assertEquals("Model.toString() should be idempotent",
                result, model.toString());
    }
}
