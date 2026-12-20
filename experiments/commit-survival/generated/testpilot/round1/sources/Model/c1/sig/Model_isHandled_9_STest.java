package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_isHandled_9_STest {

    @Test
    public void testIsHandled() {
        // Create a fresh Model instance
        Model model = new Model();

        // By default a newly created Model should not be handled
        assertFalse("New Model should not be handled", model.isHandled());

        // Mark the model as handled
        model.setHandled(true);

        // Now isHandled() must return true
        assertTrue("Model should be handled after setHandled(true)", model.isHandled());

        // Reset the flag to false and verify again
        model.setHandled(false);
        assertFalse("Model should not be handled after setHandled(false)", model.isHandled());
    }
}
