package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setKey_4_STest {

    @Test
    public void testSetKey() {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expectedKey = "myTimestampKey";

        // Act
        model.setKey(expectedKey);

        // Assert
        // Use the public getter instead of reflection – TimestampModel exposes the key via getKey().
        assertEquals("The key should be set correctly via setKey()", expectedKey, model.getKey());
    }
}
