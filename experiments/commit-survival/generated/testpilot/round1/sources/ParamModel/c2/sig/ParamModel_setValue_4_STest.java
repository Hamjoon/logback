package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ParamModel#setValue(String)}.
 */
public class ParamModel_setValue_4_STest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a fresh instance
        ParamModel param = new ParamModel();

        // Act & Assert: set a non‑null value and verify the internal state
        param.setValue("firstValue");
        assertEquals("firstValue", getPrivateValue(param));

        // Act & Assert: overwrite with another value
        param.setValue("secondValue");
        assertEquals("secondValue", getPrivateValue(param));

        // Act & Assert: set null and verify the field becomes null
        param.setValue(null);
        assertNull(getPrivateValue(param));
    }

    /**
     * Helper that uses reflection to read the private {@code value} field of {@link ParamModel}.
     *
     * @param param the instance to inspect
     * @return the current value of the private {@code value} field
     * @throws Exception if reflection fails
     */
    private static String getPrivateValue(ParamModel param) throws Exception {
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        return (String) valueField.get(param);
    }
}
