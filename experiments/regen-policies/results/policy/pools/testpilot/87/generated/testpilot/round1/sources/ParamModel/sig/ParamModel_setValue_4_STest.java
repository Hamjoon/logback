package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.ParamModel
// public void setValue(String value)
public class ParamModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Arrange
        ParamModel param = new ParamModel();

        // Act & Assert: non‑null value
        String nonNullValue = "testValue";
        param.setValue(nonNullValue);
        assertEquals("The value should be set to the provided non‑null string.", nonNullValue, param.getValue());

        // Act & Assert: null value
        param.setValue(null);
        assertNull("The value should be null after setting null.", param.getValue());

        // Act & Assert: empty string
        String emptyValue = "";
        param.setValue(emptyValue);
        assertEquals("The value should be an empty string after setting empty.", emptyValue, param.getValue());
    }
}
