package ch.qos.logback.core;

import org.junit.Test;

import static org.junit.Assert.*;

public class ContextBase_putObject_8_STest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();

        String key = "testKey";
        Object value = new Object();

        // Act – put a non‑null value
        context.putObject(key, value);

        // Assert – the object is stored
        assertSame("Stored object should be the same instance that was put",
                value, context.getObject(key));

        // Act – put a null value (should remove the entry)
        context.putObject(key, null);

        // Assert – the object is no longer present
        assertNull("Object should be removed after putting null",
                context.getObject(key));
    }
}
