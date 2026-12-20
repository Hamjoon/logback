package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Create a fresh PropertyModel instance
        PropertyModel model = new PropertyModel();

        // Initially the value should be null
        assertNull("Initial value should be null", model.getValue());

        // Set a non‑null value and verify it is stored correctly
        String firstValue = "firstValue";
        model.setValue(firstValue);
        assertEquals("Value should match the one set", firstValue, model.getValue());

        // Change the value to another non‑null string
        String secondValue = "secondValue";
        model.setValue(secondValue);
        assertEquals("Value should be updated to the new string", secondValue, model.getValue());

        // Finally set the value to null and verify the getter reflects this
        model.setValue(null);
        assertNull("Value should be null after setting null", model.getValue());
    }
}
