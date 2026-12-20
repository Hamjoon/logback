package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putObject_9_STest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "testKey";
        String value = "testValue";

        // Act
        context.putObject(key, value);

        // Assert – value is stored and retrievable
        assertEquals("The value retrieved from the context must match the one put in.",
                value, context.getObject(key));

        // Assert – putting a null key should throw IllegalArgumentException
        try {
            context.putObject(null, "anyValue");
            fail("Expected IllegalArgumentException when key is null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
