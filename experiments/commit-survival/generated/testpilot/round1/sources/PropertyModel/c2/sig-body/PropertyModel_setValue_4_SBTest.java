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

        // Act & Assert: set a non‑null value and verify the internal field is updated
        String firstValue = "firstValue";
        model.setValue(firstValue);
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals(firstValue, valueField.get(model));

        // Act & Assert: set a null value and verify the internal field becomes null
        model.setValue(null);
        assertNull(valueField.get(model));
    }
}
