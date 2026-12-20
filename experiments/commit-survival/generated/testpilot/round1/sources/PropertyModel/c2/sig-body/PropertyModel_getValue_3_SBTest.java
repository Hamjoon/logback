package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        PropertyModel model = new PropertyModel();

        // Access the private 'value' field via reflection
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // Verify that getValue() returns the value that was set
        String expected = "testValue";
        valueField.set(model, expected);
        assertEquals(expected, model.getValue());

        // Verify that getValue() correctly returns null when the field is null
        valueField.set(model, null);
        assertNull(model.getValue());
    }
}
