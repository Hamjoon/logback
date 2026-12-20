package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ParamModel_setValue_4_SBTest {

    @Test
    public void testSetValue() {
        // Arrange
        ParamModel model = new ParamModel();
        String expected = "sampleValue";

        try {
            // Act – set a non‑null value
            model.setValue(expected);

            // Assert – verify the private field was updated
            Field valueField = ParamModel.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object actual = valueField.get(model);
            assertEquals("The value field should contain the string set via setValue()", expected, actual);

            // Act – set a null value
            model.setValue(null);

            // Assert – verify the field is now null
            Object actualNull = valueField.get(model);
            assertNull("The value field should be null after setting null", actualNull);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing 'value' field: " + e);
        }
    }
}
