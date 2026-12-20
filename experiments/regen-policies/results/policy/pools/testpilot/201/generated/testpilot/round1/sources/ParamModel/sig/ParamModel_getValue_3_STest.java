package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ParamModel#getValue()}.
 */
public class ParamModel_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create an instance and inject a value via reflection
        ParamModel paramModel = new ParamModel();

        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "sampleValue";
        valueField.set(paramModel, expected);

        // Act: retrieve the value through the public getter
        String actual = paramModel.getValue();

        // Assert: the getter should return the value we injected
        assertEquals("ParamModel#getValue() should return the injected value", expected, actual);
    }
}
