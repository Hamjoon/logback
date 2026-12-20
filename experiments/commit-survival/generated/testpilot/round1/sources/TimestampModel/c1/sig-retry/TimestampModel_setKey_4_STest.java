package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setKey_4_STest {

    @Test
    public void testSetKey() throws Exception {
        // Arrange: create a fresh instance of TimestampModel
        TimestampModel model = new TimestampModel();

        // Act: set a specific key value
        String expectedKey = "myTimestampKey";
        model.setKey(expectedKey);

        // Assert: the internal 'key' field (declared in the superclass Model) should now hold the expected value.
        // Use reflection to avoid depending on the presence of a public getter.
        Field keyField = Model.class.getDeclaredField("key");
        keyField.setAccessible(true);
        Object actualKey = keyField.get(model);
        assertEquals("The key field should be updated by setKey()", expectedKey, actualKey);
    }
}
