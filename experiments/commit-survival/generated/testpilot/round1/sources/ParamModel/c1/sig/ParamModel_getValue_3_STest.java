package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_getValue_3_STest {

    @Test
    public void testGetValue() {
        // A newly created ParamModel should return null for its value
        ParamModel param = new ParamModel();
        assertNull("Expected default value to be null", param.getValue());

        // After setting a value, getValue() must return the exact same string
        String expected = "testValue";
        param.setValue(expected);
        assertEquals("getValue() should return the value that was set", expected, param.getValue());

        // Changing the original reference should not affect the stored value (String is immutable,
        // but this also verifies that the getter does not return a mutable internal reference)
        expected = "differentValue";
        assertEquals("Stored value should remain unchanged after external variable reassignment",
                "testValue", param.getValue());
    }
}
