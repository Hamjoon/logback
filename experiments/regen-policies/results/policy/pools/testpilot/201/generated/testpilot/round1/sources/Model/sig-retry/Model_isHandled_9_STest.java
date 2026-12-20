package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_isHandled_9_STest {

    /**
     * Helper method that uses reflection to set the {@code handled} flag of a {@link Model}
     * instance. This works regardless of the visibility of the original setter method.
     */
    private static void setHandled(Model model, boolean handled) throws Exception {
        java.lang.reflect.Field field = Model.class.getDeclaredField("handled");
        field.setAccessible(true);
        field.setBoolean(model, handled);
    }

    @Test
    public void testIsHandled() throws Exception {
        // Model is not abstract in the current Logback version, but to be safe we create an anonymous subclass.
        Model model = new Model() {};

        // By default a newly created Model should not be handled.
        assertFalse("New Model instance should not be handled", model.isHandled());

        // Mark the model as handled and verify the state changes accordingly.
        setHandled(model, true);
        assertTrue("Model should report handled after setHandled(true)", model.isHandled());

        // Reset the flag and verify it reports not handled again.
        setHandled(model, false);
        assertFalse("Model should report not handled after setHandled(false)", model.isHandled());
    }
}
