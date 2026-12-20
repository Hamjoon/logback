package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_STest {

    @Test
    public void testGetProperty() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act & Assert: requesting a non‑existent key should return null
        assertNull("Non‑existent key should yield null", context.getProperty("unknown"));

        // Act: put a normal property and retrieve it
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));

        // Act: put a property with a null value and verify that getProperty returns null
        context.putProperty("nullValueKey", null);
        assertNull("Key with explicit null value should return null", context.getProperty("nullValueKey"));

        // Act: overwrite an existing key and ensure the new value is returned
        context.putProperty("myKey", "newValue");
        assertEquals("newValue", context.getProperty("myKey"));
    }
}
