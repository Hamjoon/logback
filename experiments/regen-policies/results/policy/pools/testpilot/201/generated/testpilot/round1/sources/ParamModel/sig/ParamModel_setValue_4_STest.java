package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Arrange: create a fresh ParamModel instance
        ParamModel param = new ParamModel();

        // Act: set a non‑null value
        String expected = "sampleValue";
        param.setValue(expected);

        // Assert: the getter should return the exact value that was set
        assertEquals("The value returned by getValue() should match the value set via setValue()", 
                     expected, param.getValue());

        // Act: set a null value (if the implementation permits nulls)
        param.setValue(null);

        // Assert: the getter should now return null
        assertNull("After setting null, getValue() should return null", param.getValue());
    }
}
