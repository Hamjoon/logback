package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Arrange: create a fresh ParamModel instance
        ParamModel param = new ParamModel();

        // Act & Assert: set a non‑null value and verify it is stored correctly
        String firstValue = "initialValue";
        param.setValue(firstValue);
        assertEquals("The value set should be returned by getValue()", firstValue, param.getValue());

        // Act & Assert: change the value and verify the new value is stored
        String secondValue = "updatedValue";
        param.setValue(secondValue);
        assertEquals("After updating, getValue() should return the new value", secondValue, param.getValue());

        // Act & Assert: set a null value and verify that getValue() reflects the null
        param.setValue(null);
        assertNull("Setting null should result in getValue() returning null", param.getValue());
    }
}
