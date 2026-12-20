package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link DefaultShutdownHook#setDelay(Duration)}.
 */
public class DefaultShutdownHook_setDelay_2_SDTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a mock Context (the actual type required by the constructor)
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        DefaultShutdownHook hook = new DefaultShutdownHook(mockContext);

        // Create a Duration of 5 seconds
        Duration delay = new Duration(5, TimeUnit.SECONDS);

        // Act: set the delay on the hook
        hook.setDelay(delay);

        // Assert: the private field 'delay' must now hold the same Duration instance
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Duration actualDelay = (Duration) delayField.get(hook);

        // Verify that the stored Duration matches the one we set (by comparing milliseconds)
        assertEquals("Delay should be stored correctly", delay.getMilliseconds(), actualDelay.getMilliseconds());
    }
}
