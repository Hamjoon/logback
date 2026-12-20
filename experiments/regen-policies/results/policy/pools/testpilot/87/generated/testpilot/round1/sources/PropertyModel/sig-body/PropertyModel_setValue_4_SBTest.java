package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setValue_4_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act & Assert for a regular string
        String firstValue = "testValue";
        model.setValue(firstValue);

        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object storedValue = valueField.get(model);
        assertEquals("The stored value should match the value set via setValue()", firstValue, storedValue);

        // Act & Assert for a null value
        model.setValue(null);
        Object storedNull = valueField.get(model);
        assertNull("The stored value should be null after setting null via setValue()", storedNull);
    }
}
