package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putObject_8_SBTest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "testKey";
        Object firstValue = new Object();
        String secondValue = "second";

        // Act: put first value and verify retrieval
        context.putObject(key, firstValue);
        Object retrievedFirst = context.getObject(key);
        assertSame("The object retrieved should be the same instance that was put first", firstValue, retrievedFirst);

        // Act: put second value under the same key and verify it overwrites the first
        context.putObject(key, secondValue);
        Object retrievedSecond = context.getObject(key);
        assertEquals("The object retrieved should be the second value after overwrite", secondValue, retrievedSecond);
        assertNotSame("The overwritten value should not be the same instance as the first one", firstValue, retrievedSecond);
    }
}
