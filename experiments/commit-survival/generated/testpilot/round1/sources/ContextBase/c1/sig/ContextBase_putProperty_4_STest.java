package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act & Assert: put a new property and verify it is stored
        context.putProperty("firstKey", "firstValue");
        assertEquals("firstValue", context.getProperty("firstKey"));

        // Act & Assert: put a second property and verify both are present
        context.putProperty("secondKey", "secondValue");
        assertEquals("firstValue", context.getProperty("firstKey"));
        assertEquals("secondValue", context.getProperty("secondKey"));

        // Act & Assert: overwrite an existing property and verify the new value replaces the old one
        context.putProperty("firstKey", "newFirstValue");
        assertEquals("newFirstValue", context.getProperty("firstKey"));
        // Ensure the other property remains unchanged
        assertEquals("secondValue", context.getProperty("secondKey"));
    }
}
