package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_8_STest {

    @Test
    public void testGetObject() {
        // Arrange: create a ContextBase and put a known object
        ContextBase context = new ContextBase();
        String key = "myKey";
        Integer value = 42;
        context.putObject(key, value);

        // Act & Assert: retrieve the object with the same key
        Object retrieved = context.getObject(key);
        assertNotNull("Object should be found for existing key", retrieved);
        assertTrue("Retrieved object should be of type Integer", retrieved instanceof Integer);
        assertEquals("Retrieved value should match the stored value", value, retrieved);

        // Act & Assert: request a non‑existent key should return null
        assertNull("Non‑existent key should return null", context.getObject("unknownKey"));
    }
}
