package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Create a fresh instance – the value should be null initially.
        ParamModel param = new ParamModel();
        assertNull("Value should be null before it is set", param.getValue());

        // Set a concrete value and verify that getValue returns it unchanged.
        String expected = "testValue";
        param.setValue(expected);
        assertEquals("Value returned by getValue() should match the value set via setValue()", 
                     expected, param.getValue());

        // Change the value to another string and verify again.
        String another = "anotherValue";
        param.setValue(another);
        assertEquals("Value should reflect the most recent setValue() call", 
                     another, param.getValue());
    }
}
