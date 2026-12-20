package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Create a fresh instance – the default value should be null
        PropertyModel model = new PropertyModel();
        assertNull("Default value should be null", model.getValue());

        // Set a concrete value and verify that getValue returns it
        String expected = "myTestValue";
        model.setValue(expected);
        assertEquals("getValue should return the value that was set", expected, model.getValue());

        // Change the value to another string and verify again
        String another = "";
        model.setValue(another);
        assertEquals("getValue should reflect the latest assigned value", another, model.getValue());
    }
}
