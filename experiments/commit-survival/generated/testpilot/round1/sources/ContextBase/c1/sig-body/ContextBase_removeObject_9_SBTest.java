package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_9_SBTest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a context and add two distinct objects
        ContextBase context = new ContextBase();
        String key1 = "firstKey";
        String value1 = "firstValue";
        String key2 = "secondKey";
        String value2 = "secondValue";

        context.putObject(key1, value1);
        context.putObject(key2, value2);

        // Pre‑condition checks
        assertEquals("Object should be stored under key1", value1, context.getObject(key1));
        assertEquals("Object should be stored under key2", value2, context.getObject(key2));

        // Act: remove the first object
        context.removeObject(key1);

        // Assert: key1 is gone, key2 remains untouched
        assertNull("Removed key should return null", context.getObject(key1));
        assertEquals("Other keys must stay unaffected", value2, context.getObject(key2));

        // Act: attempt to remove a non‑existent key (should be a no‑op, no exception)
        context.removeObject("nonExistentKey");

        // Assert: state is unchanged
        assertNull("Removed key should still be null", context.getObject(key1));
        assertEquals("Existing key should still be present", value2, context.getObject(key2));
    }
}
