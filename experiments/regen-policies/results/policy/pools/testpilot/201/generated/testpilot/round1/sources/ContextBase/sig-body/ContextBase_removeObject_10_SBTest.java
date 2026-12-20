package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_10_SBTest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and put a test object into it
        ContextBase context = new ContextBase();
        String key = "testKey";
        Object value = new Object();

        // Act: store the object
        context.putObject(key, value);

        // Assert: the object is retrievable
        assertSame("Object should be stored and retrievable", value, context.getObject(key));

        // Act: remove the object
        context.removeObject(key);

        // Assert: the object is no longer present
        assertNull("Object should be removed and return null on get", context.getObject(key));

        // Act & Assert: removing a non‑existent key should not throw and leave the map unchanged
        try {
            context.removeObject("nonExistentKey");
        } catch (Exception e) {
            fail("removeObject should not throw when key does not exist");
        }

        // Ensure that previously removed key is still absent
        assertNull("Previously removed key should still be absent", context.getObject(key));
    }
}
