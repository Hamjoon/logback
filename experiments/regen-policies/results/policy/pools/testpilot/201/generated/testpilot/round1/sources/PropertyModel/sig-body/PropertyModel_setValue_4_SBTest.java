package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setValue_4_SBTest {

    @Test
    public void testSetValue() throws Exception {
        PropertyModel model = new PropertyModel();

        // first set a non‑null value and verify
        String first = "firstValue";
        model.setValue(first);
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object stored = valueField.get(model);
        assertEquals("The value field should contain the string set via setValue()", first, stored);

        // then set null and verify the field is cleared
        model.setValue(null);
        stored = valueField.get(model);
        assertNull("The value field should be null after setting null via setValue()", stored);
    }
}
