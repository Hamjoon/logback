package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create an instance of TimestampModel and set its key
        TimestampModel timestampModel = new TimestampModel();
        timestampModel.setKey("timestamp");   // <-- set the expected value

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be the value we set
        assertEquals("timestamp", key);
    }
}
