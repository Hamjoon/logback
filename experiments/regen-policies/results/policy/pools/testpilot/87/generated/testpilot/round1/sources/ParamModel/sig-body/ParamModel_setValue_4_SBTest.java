package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ParamModel_setValue_4_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange
        ParamModel paramModel = new ParamModel();

        // Act & Assert for a regular string
        paramModel.setValue("hello world");
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object storedValue = valueField.get(paramModel);
        assertEquals("hello world", storedValue);

        // Act & Assert for a null value
        paramModel.setValue(null);
        storedValue = valueField.get(paramModel);
        assertNull(storedValue);
    }
}
