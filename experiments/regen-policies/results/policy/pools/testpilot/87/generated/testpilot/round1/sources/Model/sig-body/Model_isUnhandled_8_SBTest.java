package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Model_isUnhandled_8_SBTest {

    @Test
    public void testIsUnhandled() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Access the private 'handled' field via reflection
        Field handledField = Model.class.getDeclaredField("handled");
        handledField.setAccessible(true);

        // Scenario 1: handled == true  => isUnhandled() should be false
        handledField.setBoolean(model, true);
        assertFalse("When handled is true, isUnhandled() must return false", model.isUnhandled());

        // Scenario 2: handled == false => isUnhandled() should be true
        handledField.setBoolean(model, false);
        assertTrue("When handled is false, isUnhandled() must return true", model.isUnhandled());
    }
}
