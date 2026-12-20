package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DefaultShutdownHook_setDelay_2_SBTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create the hook and a mock Duration
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration mockDelay = Mockito.mock(Duration.class);

        // Act: set the delay
        hook.setDelay(mockDelay);

        // Assert: the private field "delay" now holds the same instance we passed
        java.lang.reflect.Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object actual = delayField.get(hook);
        assertSame("The delay field should be set to the provided Duration instance", mockDelay, actual);
    }
}
