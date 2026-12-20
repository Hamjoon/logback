package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() throws Exception {
        // By default a newly created Model should be unhandled
        Model model = new Model();
        assertTrue("A fresh Model instance must be unhandled", model.isUnhandled());

        // Use reflection to change the private 'handled' flag to true
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);
        handledField.setBoolean(model, true);
        assertFalse("After setting handled to true, isUnhandled should return false", model.isUnhandled());

        // Reset to unhandled and verify again
        handledField.setBoolean(model, false);
        assertTrue("After resetting handled to false, isUnhandled should return true again", model.isUnhandled());
    }
}
