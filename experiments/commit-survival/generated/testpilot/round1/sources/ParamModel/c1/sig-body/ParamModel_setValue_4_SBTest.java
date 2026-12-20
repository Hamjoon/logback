package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_setValue_4_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange
        ParamModel model = new ParamModel();

        // Act & Assert: set a non‑null value
        model.setValue("hello");
        java.lang.reflect.Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals("hello", valueField.get(model));

        // Act & Assert: set a null value
        model.setValue(null);
        assertNull(valueField.get(model));
    }
}
