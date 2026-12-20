package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link PropertyModel#getValue()}.
 * This single test verifies that the method returns the value that is
 * stored internally, including the {@code null} case.
 */
public class PropertyModel_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Create an instance using the default constructor.
        PropertyModel model = new PropertyModel();

        // Access the private 'value' field via reflection.
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // 1. Set a non‑null value and verify it is returned.
        String expected = "testValue";
        valueField.set(model, expected);
        assertEquals("The getValue() method should return the value that was set.", expected, model.getValue());

        // 2. Set the field to null and verify that getValue() returns null.
        valueField.set(model, null);
        assertNull("The getValue() method should return null when the internal value is null.", model.getValue());
    }
}
