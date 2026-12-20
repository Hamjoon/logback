package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_isHandled_9_STest {

    @Test
    public void testIsHandled() {
        // Model is not abstract in the current Logback version, but to be safe we create an anonymous subclass.
        Model model = new Model() {};

        // By default a newly created Model should not be handled.
        assertFalse("New Model instance should not be handled", model.isHandled());

        // Mark the model as handled and verify the state changes accordingly.
        model.setHandled(true);
        assertTrue("Model should report handled after setHandled(true)", model.isHandled());

        // Reset the flag and verify it reports not handled again.
        model.setHandled(false);
        assertFalse("Model should report not handled after setHandled(false)", model.isHandled());
    }
}
