package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_removeObject_10_SBTest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and add two objects
        ContextBase context = new ContextBase();
        String key1 = "firstKey";
        String key2 = "secondKey";
        String value1 = "firstValue";
        String value2 = "secondValue";

        context.putObject(key1, value1);
        context.putObject(key2, value2);

        // Verify that both objects are present
        assertEquals("Object for key1 should be stored", value1, context.getObject(key1));
        assertEquals("Object for key2 should be stored", value2, context.getObject(key2));

        // Act: remove the first object
        context.removeObject(key1);

        // Assert: the removed key no longer returns a value
        assertNull("Removed key should return null", context.getObject(key1));

        // Assert: the other key is unaffected
        assertEquals("Other key should remain unchanged", value2, context.getObject(key2));

        // Act: attempt to remove a non‑existent key (should be a no‑op, not throw)
        context.removeObject("nonExistentKey");

        // Assert: state remains unchanged
        assertNull("Non‑existent key removal should still be null", context.getObject("nonExistentKey"));
        assertEquals("Existing key should still be present after non‑existent removal", value2, context.getObject(key2));
    }
}
