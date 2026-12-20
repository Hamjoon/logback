package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#putObject(String, Object)}.
 */
public class ContextBase_putObject_9_STest {

    @Test
    public void testPutObject() {
        // Arrange
        ContextBase context = new ContextBase();

        // Use a mock StatusManager to verify error handling for a null key
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        String key = "testKey";
        String firstValue = "firstValue";

        // Act – normal put
        context.putObject(key, firstValue);

        // Assert – value is stored and retrievable
        assertSame("The stored object should be the same instance as the one put",
                firstValue, context.getObject(key));

        // Act – override the same key with a new value
        String secondValue = "secondValue";
        context.putObject(key, secondValue);

        // Assert – the new value replaces the old one
        assertSame("The new value should replace the previous one for the same key",
                secondValue, context.getObject(key));

        // Act – attempt to put an object with a null key
        context.putObject(null, "valueForNullKey");

        // Assert – an error should be reported to the StatusManager
        Mockito.verify(mockStatusManager).addError(Mockito.argThat(
                (String msg) -> msg != null && msg.toLowerCase().contains("key cannot be null")));

        // Also verify that getObject(null) simply returns null and does not throw
        assertNull("Getting an object with a null key should return null", context.getObject(null));
    }
}
