package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setValue_4_STest {

    @Test
    public void testSetValue() throws Exception {
        // Create a fresh instance
        PropertyModel pm = new PropertyModel();

        // Set a non‑null value and verify the internal state
        pm.setValue("hello world");
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object storedValue = valueField.get(pm);
        assertEquals("hello world", storedValue);

        // Set a null value and verify that the internal field becomes null
        pm.setValue(null);
        Object storedNull = valueField.get(pm);
        assertNull(storedNull);
    }
}
