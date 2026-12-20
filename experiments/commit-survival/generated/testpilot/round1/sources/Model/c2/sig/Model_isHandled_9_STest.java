package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isHandled()}.
 *
 * The test verifies the default state of a newly created {@code Model}
 * instance and also checks that the method reflects changes to the
 * internal {@code handled} flag.  Because the flag is private and
 * there is no public mutator in the current API, the test uses
 * reflection to modify the field directly.
 */
public class Model_isHandled_9_STest {

    @Test
    public void testIsHandled() throws Exception {
        // Create a fresh Model instance.
        Model model = new Model();

        // By contract a new Model should not be marked as handled.
        assertFalse("New Model should not be handled", model.isHandled());

        // Locate the private 'handled' field via reflection.
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Flip the flag to true and verify that isHandled() reflects the change.
        handledField.setBoolean(model, true);
        assertTrue("Model should report handled after flag is set", model.isHandled());

        // Reset the flag to false and verify again.
        handledField.setBoolean(model, false);
        assertFalse("Model should report not handled after flag is cleared", model.isHandled());
    }
}
