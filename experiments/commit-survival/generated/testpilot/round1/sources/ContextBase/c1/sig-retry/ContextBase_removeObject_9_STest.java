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

        // Act: remove the object (method returns void in this version)
        context.removeObject(key);

        // Assert: after removal the key should no longer be present
        assertNull("After removal, getObject should return null", context.getObject(key));

        // Act & Assert: removing a non‑existent key should not throw and does nothing
        // (removeObject returns void, so we just call it to ensure no exception)
        context.removeObject("nonExistentKey");
        // No further assertions needed; the test will fail if an exception is thrown
    }
}
