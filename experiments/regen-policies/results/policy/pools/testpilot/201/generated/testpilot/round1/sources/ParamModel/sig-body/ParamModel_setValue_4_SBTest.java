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
        String expected = "sampleValue";

        // Act
        paramModel.setValue(expected);

        // Assert – use reflection to read the private 'value' field
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object actual = valueField.get(paramModel);

        assertEquals("The value set via setValue should be stored in the 'value' field",
                     expected, actual);
    }
}
