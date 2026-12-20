package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setValue_4_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a fresh PropertyModel instance
        PropertyModel model = new PropertyModel();

        // Act: set an initial value
        model.setValue("initial");

        // Assert: the private field 'value' should now contain "initial"
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals("initial", valueField.get(model));

        // Act: change the value
        model.setValue("updated");

        // Assert: the field should reflect the new value
        assertEquals("updated", valueField.get(model));
    }
}
