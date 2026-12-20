package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_8_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a ContextBase and store a test object
        ContextBase context = new ContextBase();
        String key = "myKey";
        Object expected = new Object();
        context.putObject(key, expected);

        // Act: retrieve the object using the same key
        Object actual = context.getObject(key);

        // Assert: the retrieved object should be the same instance that was stored
        assertSame("The object retrieved should be the same as the one stored", expected, actual);

        // Also verify that requesting a non‑existent key returns null
        assertNull("Getting a non‑existent key should return null", context.getObject("unknownKey"));
    }
}
