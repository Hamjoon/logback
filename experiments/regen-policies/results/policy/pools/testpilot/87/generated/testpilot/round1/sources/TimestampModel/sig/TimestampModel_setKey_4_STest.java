package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setKey_4_STest {

    @Test
    public void testSetKey() {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act & Assert: set a non‑null key and verify it is stored correctly
        String expectedKey = "myTimestampKey";
        model.setKey(expectedKey);
        assertEquals("The key should be set to the provided non‑null value", expectedKey, model.getKey());

        // Act & Assert: set a null key and verify the model reflects the null assignment
        model.setKey(null);
        assertNull("The key should be null after setting a null value", model.getKey());
    }
}
