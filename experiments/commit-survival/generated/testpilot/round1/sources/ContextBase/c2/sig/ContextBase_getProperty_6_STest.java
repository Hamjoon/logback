package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_STest {

    @Test
    public void testGetProperty() {
        // Arrange: create a ContextBase and set a known property
        ContextBase context = new ContextBase();
        String key = "myKey";
        String value = "myValue";
        context.putProperty(key, value);

        // Act & Assert: retrieving the existing property returns the correct value
        assertEquals("The property value should match the one that was put.", value, context.getProperty(key));

        // Act & Assert: retrieving a non‑existent property returns null
        assertNull("A property that was never set should return null.", context.getProperty("unknownKey"));
    }
}
