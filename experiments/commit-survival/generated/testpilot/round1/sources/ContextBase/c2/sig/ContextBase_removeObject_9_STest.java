package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_9_STest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and store an object
        ContextBase context = new ContextBase();
        String key = "testKey";
        String value = "testValue";
        context.putObject(key, value);

        // Act: remove the object
        Object removed = context.removeObject(key);

        // Assert: the returned object is the one we stored
        assertEquals("removeObject should return the previously stored value", value, removed);
        // The key should no longer be present in the context
        assertNull("After removal, getObject should return null", context.getObject(key));

        // Act: attempt to remove the same key again (which no longer exists)
        Object removedAgain = context.removeObject(key);

        // Assert: removing a non‑existent key should return null
        assertNull("Removing a non‑existent key should return null", removedAgain);
    }
}
