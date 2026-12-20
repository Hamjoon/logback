package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ParamModel_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a fresh instance of ParamModel
        ParamModel model = new ParamModel();

        // Use reflection to set the private 'value' field (since no public setter is guaranteed)
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // Act & Assert: first with a non‑null value
        String expected = "sampleValue";
        valueField.set(model, expected);
        assertEquals("The getter should return the value that was set via reflection",
                     expected, model.getValue());

        // Act & Assert: then with a null value
        valueField.set(model, null);
        assertNull("The getter should return null when the underlying field is null",
                   model.getValue());
    }
}
