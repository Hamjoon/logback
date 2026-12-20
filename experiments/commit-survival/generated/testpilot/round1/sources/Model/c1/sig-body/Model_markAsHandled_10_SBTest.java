package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_markAsHandled_10_SBTest {

    @Test
    public void testMarkAsHandled() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Use reflection to access the private/protected 'handled' field
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Pre‑condition: the model should not be marked as handled yet
        assertFalse("Model should initially be unhandled", (Boolean) handledField.get(model));

        // Act: invoke the method under test
        model.markAsHandled();

        // Assert: the 'handled' flag must now be true
        assertTrue("Model should be marked as handled after calling markAsHandled()", 
                   (Boolean) handledField.get(model));
    }
}
