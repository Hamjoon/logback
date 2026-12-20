package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isHandled()}.
 */
public class Model_isHandled_9_SBTest {

    @Test
    public void testIsHandled() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Access the private 'handled' field via reflection
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // 1. Verify the default value (should be false if not explicitly set)
        assertFalse("Default handled flag should be false", model.isHandled());

        // 2. Set the flag to true and verify
        handledField.setBoolean(model, true);
        assertTrue("Handled flag should be true after setting to true", model.isHandled());

        // 3. Set the flag back to false and verify
        handledField.setBoolean(model, false);
        assertFalse("Handled flag should be false after setting to false", model.isHandled());
    }
}
