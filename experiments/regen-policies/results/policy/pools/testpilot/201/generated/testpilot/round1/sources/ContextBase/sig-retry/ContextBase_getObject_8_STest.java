package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_8_STest {

    @Test
    public void testGetObject() {
        ContextBase context = new ContextBase();

        // 1. Retrieving a non‑existent key should return null.
        assertNull("Expected null for a missing key", context.getObject("missingKey"));

        // 2. After putting an object, getObject should return the same instance.
        String key = "testKey";
        Integer expectedValue = 123;
        context.putObject(key, expectedValue);
        assertEquals("Expected the stored object to be returned", expectedValue, context.getObject(key));

        // 3. Passing a null key must throw NullPointerException (as per current implementation).
        try {
            context.getObject(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException e) {
            // Expected exception – test passes.
        }
    }
}
