package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_7_STest {

    @Test
    public void testGetObject() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act & Assert: retrieving a non‑existent key should return null
        assertNull("Expected null for unknown key", context.getObject("unknownKey"));

        // Arrange: put an object into the context
        String key = "testKey";
        Object expected = new Object();
        context.putObject(key, expected);

        // Act & Assert: the same object should be returned for the stored key
        Object actual = context.getObject(key);
        assertSame("The object retrieved should be the same instance that was stored", expected, actual);
    }
}
