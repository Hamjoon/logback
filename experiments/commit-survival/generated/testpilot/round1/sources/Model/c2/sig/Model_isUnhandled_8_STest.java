package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() {
        // By default a newly created Model should be unhandled
        Model model = new Model();
        assertTrue("A fresh Model instance must be unhandled", model.isUnhandled());

        // Mark the model as handled and verify that isUnhandled reflects the change
        model.setHandled(true);
        assertFalse("After setting handled to true, isUnhandled should return false", model.isUnhandled());

        // Reset to unhandled and verify again
        model.setHandled(false);
        assertTrue("After resetting handled to false, isUnhandled should return true again", model.isUnhandled());
    }
}
