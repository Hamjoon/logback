package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setKey_4_STest {

    @Test
    public void testSetKey() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expectedKey = "myTimestampKey";

        // Act
        model.setKey(expectedKey);

        // Assert using reflection to verify the private 'key' field was set correctly
        Field keyField = TimestampModel.class.getDeclaredField("key");
        keyField.setAccessible(true);
        Object actualKey = keyField.get(model);
        assertEquals("The key field should contain the value passed to setKey()", expectedKey, actualKey);
    }
}
