package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Arrange: create a ParamModel and set a known value
        ParamModel param = new ParamModel();
        String expected = "expectedValue";
        param.setValue(expected);

        // Act: retrieve the value via the getter
        String actual = param.getValue();

        // Assert: the retrieved value matches what was set
        assertEquals("ParamModel#getValue() should return the value set via setValue()", expected, actual);
    }
}
