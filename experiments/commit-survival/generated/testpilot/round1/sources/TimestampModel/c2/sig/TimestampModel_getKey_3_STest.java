package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create an instance of TimestampModel
        TimestampModel timestampModel = new TimestampModel();

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be the expected constant value
        assertEquals("timestamp", key);
    }
}
