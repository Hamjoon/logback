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

        // Act: invoke the method under test
        model.markAsHandled();

        // Assert: the private 'handled' field must now be true
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        boolean handled = (boolean) handledField.get(model);
        assertTrue("The model should be marked as handled after calling markAsHandled()", handled);
    }
}
