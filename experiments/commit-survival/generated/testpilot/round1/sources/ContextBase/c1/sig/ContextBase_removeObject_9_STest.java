package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_9_STest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a context and put an object under a key
        ContextBase context = new ContextBase();
        String key = "testKey";
        Object value = new Object();
        context.putObject(key, value);

        // Act: remove the object
        Object removed = context.removeObject(key);

        // Assert: the removed object should be the same as the one we put
        assertSame("removeObject should return the previously stored object", value, removed);
        // The key should no longer be present in the context
        assertNull("After removal, getObject should return null", context.getObject(key));

        // Act & Assert: removing a non‑existent key should return null and not throw
        assertNull("Removing a non‑existent key should return null", context.removeObject("nonExistentKey"));
    }
}
