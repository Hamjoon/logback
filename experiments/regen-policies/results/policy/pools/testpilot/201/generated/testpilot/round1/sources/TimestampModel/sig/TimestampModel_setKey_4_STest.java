package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setKey_4_STest {

    @Test
    public void testSetKey() {
        TimestampModel model = new TimestampModel();

        // Verify that a normal key is stored correctly
        String key = "myTimestampKey";
        model.setKey(key);
        assertEquals("The key should be set to the provided value", key, model.getKey());

        // Verify that setting the key to null clears the value
        model.setKey(null);
        assertNull("The key should be null after setting it to null", model.getKey());
    }
}
