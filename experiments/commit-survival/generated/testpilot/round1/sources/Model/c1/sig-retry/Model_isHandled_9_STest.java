package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Model_isHandled_9_STest {

    /**
     * Helper that uses reflection to set the private {@code handled} flag
     * on a {@link Model} instance. This works regardless of the visibility
     * of the actual setter (which does not exist in the current version).
     */
    private void setHandledViaReflection(Model model, boolean value) throws Exception {
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, value);
    }

    @Test
    public void testIsHandled() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // By default a newly created Model should not be handled
        assertFalse("New Model should not be handled", model.isHandled());

        // Mark the model as handled using reflection
        setHandledViaReflection(model, true);
        // Now isHandled() must return true
        assertTrue("Model should be handled after setting flag to true", model.isHandled());

        // Reset the flag to false and verify again
        setHandledViaReflection(model, false);
        assertFalse("Model should not be handled after setting flag to false", model.isHandled());
    }
}
