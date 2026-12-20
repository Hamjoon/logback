package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putObject_9_SBTest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "myKey";
        String firstValue = "firstValue";
        String secondValue = "secondValue";

        // Act: put first value
        context.putObject(key, firstValue);

        // Assert: the value can be retrieved and matches the first value
        assertEquals("The retrieved object should match the first value put into the context",
                firstValue, context.getObject(key));

        // Act: put a second value with the same key (should replace)
        context.putObject(key, secondValue);

        // Assert: the value is now the second one
        assertEquals("The retrieved object should be replaced by the second value",
                secondValue, context.getObject(key));

        // Act: put a null value (should store null, not throw)
        context.putObject(key, null);

        // Assert: the key still exists and maps to null
        assertTrue("The context should still contain the key after putting null",
                context.getObjectMap().containsKey(key));
        assertNull("The value associated with the key should be null after putting null",
                context.getObject(key));
    }
}
