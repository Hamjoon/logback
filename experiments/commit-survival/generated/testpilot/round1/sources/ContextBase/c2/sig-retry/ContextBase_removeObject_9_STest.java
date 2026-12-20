package ch.qos.logback.core;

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

        // Verify that the object was stored correctly
        assertEquals("Object should be stored correctly", value, context.getObject(key));

        // Act: remove the object
        context.removeObject(key);

        // Assert: the key should no longer be present in the context
        assertNull("After removal, getObject should return null", context.getObject(key));

        // Act: attempt to remove the same key again (which no longer exists)
        // No exception should be thrown; the method returns void.
        try {
            context.removeObject(key);
        } catch (Exception e) {
            fail("Removing a non‑existent key should not throw an exception");
        }
    }
}
