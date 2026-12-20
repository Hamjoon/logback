package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ParamModel#getValue()}.
 */
public class ParamModel_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a ParamModel instance and inject a known value via reflection.
        ParamModel paramModel = new ParamModel();

        // The field name in ParamModel that stores the value is assumed to be "value".
        // Using reflection makes the test independent of the presence of a public setter.
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "expectedValue";
        valueField.set(paramModel, expected);

        // Act: retrieve the value through the public getter.
        String actual = paramModel.getValue();

        // Assert: the getter should return the value that was injected.
        assertEquals("ParamModel#getValue() should return the value set in the field", expected, actual);
    }
}
