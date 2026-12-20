package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#markAsHandled()}.
 *
 * The {@code Model} class does not expose a public accessor for the
 * internal {@code handled} flag, therefore this test uses reflection to
 * verify that the flag is toggled to {@code true} after invoking
 * {@code markAsHandled()}.
 */
public class Model_markAsHandled_10_STest {

    @Test
    public void testMarkAsHandled() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Ensure the initial state is not handled
        assertFalse("Model should initially be unhandled", getHandledFlag(model));

        // Act: mark the model as handled
        model.markAsHandled();

        // Assert: the internal flag must now be true
        assertTrue("Model should be marked as handled after markAsHandled()", getHandledFlag(model));
    }

    /**
     * Uses reflection to read the private {@code handled} boolean field from a {@link Model}
     * instance. This helper isolates the reflective logic so the test method stays
     * focused on behaviour.
     *
     * @param model the Model instance to inspect
     * @return the value of the private {@code handled} field
     * @throws Exception if the field cannot be accessed
     */
    private static boolean getHandledFlag(Model model) throws Exception {
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        return handledField.getBoolean(model);
    }
}
