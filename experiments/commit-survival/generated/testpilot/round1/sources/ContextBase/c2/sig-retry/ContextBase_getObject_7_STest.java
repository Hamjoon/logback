package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getObject_7_STest {

    @Test
    public void testGetObject() {
        ContextBase context = new ContextBase();

        // 1. When the key is not present, getObject should return null.
        assertNull("Expected null for a missing key", context.getObject("missingKey"));

        // 2. After putting an object, getObject should return the same instance.
        String key = "myKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame("Expected the same object that was put into the context", value, context.getObject(key));

        // 3. Passing a null key should result in NullPointerException (as per current implementation).
        try {
            context.getObject(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException e) {
            // expected path
        }
    }
}
