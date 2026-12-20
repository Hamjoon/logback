package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putObject_8_SBTest {

    @Test
    public void testPutObject() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: put a first object and verify retrieval
        String key = "myKey";
        String firstValue = "firstValue";
        context.putObject(key, firstValue);

        Object retrieved = context.getObject(key);
        assertEquals("The retrieved object should match the first value put into the context",
                firstValue, retrieved);

        // Act: put a second object with the same key (should replace the first)
        String secondValue = "secondValue";
        context.putObject(key, secondValue);

        // Assert: the value associated with the key is now the second one
        Object retrievedAfterReplace = context.getObject(key);
        assertEquals("Putting a second value with the same key should replace the previous one",
                secondValue, retrievedAfterReplace);
    }
}
