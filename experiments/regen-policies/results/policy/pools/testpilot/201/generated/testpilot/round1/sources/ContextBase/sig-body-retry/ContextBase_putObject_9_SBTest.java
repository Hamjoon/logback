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

        // Act & Assert: first insertion
        String firstValue = "firstValue";
        context.putObject(key, firstValue);
        Object retrieved = context.getObject(key);
        assertSame("The retrieved object should be the same instance that was put", firstValue, retrieved);

        // Act & Assert: overwrite with a different value
        Integer secondValue = 42;
        context.putObject(key, secondValue);
        Object retrievedAfterOverwrite = context.getObject(key);
        assertSame("The value should be overwritten with the new instance", secondValue, retrievedAfterOverwrite);
        assertNotEquals("The new value should differ from the old one", firstValue, retrievedAfterOverwrite);

        // Act & Assert: remove the key (since ConcurrentHashMap does not accept null values)
        context.removeObject(key);
        assertNull("Removing the key should result in a null value on retrieval", context.getObject(key));
    }
}
