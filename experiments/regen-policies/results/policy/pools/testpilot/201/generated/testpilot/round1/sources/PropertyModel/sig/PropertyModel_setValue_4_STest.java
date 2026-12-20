package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Create a fresh PropertyModel instance
        PropertyModel model = new PropertyModel();

        // Verify that the default value is null
        assertNull("Initial value should be null", model.getValue());

        // Set a non‑null value and verify it is stored correctly
        String firstValue = "firstValue";
        model.setValue(firstValue);
        assertEquals("Value should be set to firstValue", firstValue, model.getValue());

        // Change the value to another non‑null string
        String secondValue = "secondValue";
        model.setValue(secondValue);
        assertEquals("Value should be updated to secondValue", secondValue, model.getValue());

        // Set the value to null and verify that the getter reflects this
        model.setValue(null);
        assertNull("Value should be null after setting null", model.getValue());
    }
}
