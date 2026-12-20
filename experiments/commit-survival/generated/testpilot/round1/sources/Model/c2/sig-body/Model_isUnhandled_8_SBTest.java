package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_isUnhandled_8_SBTest {

    @Test
    public void testIsUnhandled() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // By default the 'handled' flag should be false, therefore isUnhandled() must return true
        assertTrue("Model should be unhandled when created", model.isUnhandled());

        // Use reflection to flip the private 'handled' field to true
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, true);

        // Now isUnhandled() must return false
        assertFalse("Model should not be unhandled after setting handled to true", model.isUnhandled());

        // Reset the flag back to false and verify again
        handledField.setBoolean(model, false);
        assertTrue("Model should be unhandled again after resetting handled to false", model.isUnhandled());
    }
}
