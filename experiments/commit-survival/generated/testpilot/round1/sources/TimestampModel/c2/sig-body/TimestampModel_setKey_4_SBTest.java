package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setKey_4_SBTest {

    @Test
    public void testSetKey() {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expectedKey = "myTimestampKey";

        // Act
        model.setKey(expectedKey);

        // Assert
        assertEquals("The name should be set to the provided key", expectedKey, model.getName());

        // Additional check: setting a null key should result in a null name
        model.setKey(null);
        assertNull("The name should become null when a null key is set", model.getName());
    }
}
