package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultShutdownHook_setDelay_2_STest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook and a Duration instance
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = Duration.buildBySeconds(10);

        // Act: set the delay
        hook.setDelay(expectedDelay);

        // Assert: the private field "delay" now holds the same instance
        java.lang.reflect.Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Duration actualDelay = (Duration) delayField.get(hook);
        assertSame("The delay field should reference the Duration passed to setDelay()", expectedDelay, actualDelay);
    }
}
