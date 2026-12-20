package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setKey_4_SBTest {

    @Test
    public void testSetKey() {
        // Arrange
        TimestampModel model = new TimestampModel();

        // Act & Assert 1: normal non‑null key
        String key = "myTimestampKey";
        model.setKey(key);
        assertEquals("The name should be set to the provided key", key, model.getName());

        // Act & Assert 2: null key (should clear the name)
        model.setKey(null);
        assertNull("The name should be null after setting a null key", model.getName());
    }
}
