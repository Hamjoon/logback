package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isHandled()}.
 *
 * The {@code Model} class stores a boolean flag that indicates whether the model
 * has been handled.  The flag is initially {@code false} and can be changed
 * (internally) via a private field named {@code handled}.  This test verifies
 * the default value and that the method reflects changes made to the field
 * through reflection.
 */
public class Model_isHandled_9_STest {

    @Test
    public void testIsHandled() throws Exception {
        // Create a concrete instance of Model (it may be abstract, so we use an anonymous subclass)
        Model model = new Model() {
            // No additional behaviour required for this test
        };

        // 1. By contract the model should not be handled immediately after construction.
        assertFalse("Model should not be handled after default construction", model.isHandled());

        // 2. Use reflection to set the private 'handled' field to true.
        //    The field name is based on the current Logback source; if it changes,
        //    the test will fail, which is appropriate because the contract has changed.
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, true);

        // 3. Verify that isHandled() now returns true.
        assertTrue("Model should report handled after the internal flag is set to true", model.isHandled());
    }
}
