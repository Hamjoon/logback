package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#markAsHandled()}.
 */
public class Model_markAsHandled_10_SBTest {

    @Test
    public void testMarkAsHandled() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Use reflection to access the private 'handled' field
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Pre‑condition: the field should be false before the method call
        assertFalse("handled should be false before markAsHandled()", (boolean) handledField.get(model));

        // Act: invoke the method under test
        model.markAsHandled();

        // Assert: the field must now be true
        assertTrue("handled should be true after markAsHandled()", (boolean) handledField.get(model));
    }
}
