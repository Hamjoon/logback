package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_8_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a ContextBase and put a known object into it
        ContextBase context = new ContextBase();
        String key = "myKey";
        Integer expectedValue = 42;
        context.putObject(key, expectedValue);

        // Act: retrieve the object with the same key
        Object actualValue = context.getObject(key);

        // Assert: the retrieved object matches the stored one
        assertEquals("The object retrieved should be the same as the one stored", expectedValue, actualValue);

        // Act & Assert: requesting a non‑existent key should return null
        assertNull("Getting a non‑existent key should return null", context.getObject("unknownKey"));
    }
}
