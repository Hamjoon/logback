package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_9_SBTest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and put an object into it
        ContextBase context = new ContextBase();
        String key = "testKey";
        String value = "testValue";

        // putObject is the counterpart that stores the value in the internal map
        context.putObject(key, value);
        assertEquals("Object should be stored before removal", value, context.getObject(key));

        // Act: remove the object
        context.removeObject(key);

        // Assert: the object should no longer be retrievable
        assertNull("Object should be null after removal", context.getObject(key));

        // Also verify that removing a non‑existent key does not throw and leaves the map unchanged
        // (no exception expected)
        context.removeObject("nonExistentKey");
        // The previously removed key should still be absent
        assertNull("Previously removed key should remain absent", context.getObject(key));
    }
}
