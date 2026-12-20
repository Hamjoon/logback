package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_isHandled_9_SBTest {

    @Test
    public void testIsHandled() throws Exception {
        Model model = new Model();

        // Access the private 'handled' field via reflection
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Set to true and verify
        handledField.setBoolean(model, true);
        assertTrue("Model.isHandled() should return true when 'handled' is true", model.isHandled());

        // Set to false and verify
        handledField.setBoolean(model, false);
        assertFalse("Model.isHandled() should return false when 'handled' is false", model.isHandled());
    }
}
