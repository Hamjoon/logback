package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ContextBase#removeObject(String)}.
 *
 * The original test expected {@code removeObject} to return the removed
 * object, but the actual Logback API defines the method as {@code void}.
 * This fixed version verifies the side‑effects of the call instead.
 */
public class ContextBase_removeObject_10_STest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and put a key/value pair into it
        ContextBase context = new ContextBase();
        String key = "testKey";
        String value = "testValue";

        // Verify that the object is stored correctly
        context.putObject(key, value);
        assertEquals("Object should be stored before removal", value, context.getObject(key));

        // Act: remove the object (method returns void)
        context.removeObject(key);

        // Assert: after removal the key should no longer be present
        assertNull("Object should no longer be present after removal", context.getObject(key));

        // Removing a non‑existent key should be a no‑op and must not throw
        // (the method returns void, so we just call it)
        context.removeObject(key);
        // No exception means the test passes
    }
}
