package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_7_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a ContextBase and store a value under a key
        ContextBase context = new ContextBase();
        String key = "testKey";
        String expectedValue = "testValue";
        context.putObject(key, expectedValue);

        // Act: retrieve the stored value
        Object actualValue = context.getObject(key);

        // Assert: the retrieved value matches the stored one
        assertEquals("The object retrieved should match the one stored.", expectedValue, actualValue);

        // Also verify that requesting a non‑existent key returns null
        assertNull("Getting a non‑existent key should return null.", context.getObject("missingKey"));
    }
}
