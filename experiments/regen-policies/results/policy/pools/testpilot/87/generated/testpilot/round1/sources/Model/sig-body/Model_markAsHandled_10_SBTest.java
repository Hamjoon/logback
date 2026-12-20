package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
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

        // Use reflection to obtain the private 'handled' field
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Assert the initial state is false (or the default value)
        assertFalse("handled should be false before markAsHandled()", (boolean) handledField.get(model));

        // Act: invoke the method under test
        model.markAsHandled();

        // Assert: the field should now be true
        assertTrue("handled should be true after markAsHandled()", (boolean) handledField.get(model));
    }
}
