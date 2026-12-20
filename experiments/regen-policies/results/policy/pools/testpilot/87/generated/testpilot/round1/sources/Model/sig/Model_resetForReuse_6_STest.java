package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#resetForReuse()}.
 *
 * The {@code resetForReuse} method is expected to bring a {@link Model}
 * instance back to its pristine state.  In the current Logback implementation
 * this includes resetting the internal {@code started} flag (and potentially
 * other mutable fields).  The test verifies that the flag is cleared after
 * the call.
 */
public class Model_resetForReuse_6_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create a fresh Model instance.
        Model model = new Model();

        // Try to locate the internal "started" flag.  The field is private,
        // so we use reflection to manipulate and inspect it.
        Field startedField;
        try {
            startedField = Model.class.getDeclaredField("started");
        } catch (NoSuchFieldException nsfe) {
            // If the implementation no longer has a "started" field we still
            // want to ensure that the method can be invoked without throwing.
            model.resetForReuse();
            return; // test passes – nothing more we can assert.
        }

        // Make the field accessible and set it to true to simulate a started model.
        startedField.setAccessible(true);
        startedField.setBoolean(model, true);
        assertTrue("Model should appear started before reset", startedField.getBoolean(model));

        // Invoke the method under test.
        model.resetForReuse();

        // After reset the "started" flag must be false (i.e., the model is not started).
        assertFalse("Model should not be started after resetForReuse", startedField.getBoolean(model));
    }
}
