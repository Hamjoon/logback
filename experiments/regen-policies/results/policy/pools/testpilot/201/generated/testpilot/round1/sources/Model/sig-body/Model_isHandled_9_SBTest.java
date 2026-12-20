package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link Model#isHandled()}.
 *
 * The test verifies that the {@code isHandled()} method returns the current
 * value of the private {@code handled} field. Because {@code Model} does not
 * expose a public mutator for this field, the test uses reflection to
 * modify the field directly and then asserts the expected result.
 */
public class Model_isHandled_9_SBTest {

    @Test
    public void testIsHandled() throws Exception {
        // Create a fresh instance of Model.
        Model model = new Model();

        // By default the 'handled' flag should be false (the typical default for a boolean).
        assertFalse("Initially, isHandled() should return false", model.isHandled());

        // Use reflection to set the private 'handled' field to true.
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, true);

        // Now isHandled() must reflect the updated value.
        assertTrue("After setting the field to true, isHandled() should return true", model.isHandled());

        // Reset the field back to false to ensure the getter works both ways.
        handledField.setBoolean(model, false);
        assertFalse("After resetting the field to false, isHandled() should return false", model.isHandled());
    }
}
