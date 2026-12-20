package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() {
        ComponentModel model = new ComponentModel();

        // Verify that a normal class name is stored correctly
        String expected = "ch.qos.logback.core.AppenderBase";
        model.setClassName(expected);
        assertEquals("The className should be set to the provided value", expected, model.getClassName());

        // Verify that setting a null value results in a null field
        model.setClassName(null);
        assertNull("The className should be null after setting null", model.getClassName());
    }
}
