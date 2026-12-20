package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() {
        ComponentModel model = new ComponentModel();

        // Verify default value is null (or empty, depending on implementation)
        assertNull("Initial className should be null", model.getClassName());

        // Set a regular class name and verify it is stored correctly
        String firstName = "ch.qos.logback.core.Appender";
        model.setClassName(firstName);
        assertEquals("className should be set to the provided value", firstName, model.getClassName());

        // Overwrite with another value
        String secondName = "ch.qos.logback.core.encoder.Encoder";
        model.setClassName(secondName);
        assertEquals("className should be updated to the new value", secondName, model.getClassName());

        // Set to null and verify the field becomes null
        model.setClassName(null);
        assertNull("className should be null after setting null", model.getClassName());
    }
}
