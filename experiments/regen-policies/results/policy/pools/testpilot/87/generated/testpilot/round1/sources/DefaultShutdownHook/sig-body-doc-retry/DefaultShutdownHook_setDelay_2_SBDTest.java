package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;

public class DefaultShutdownHook_setDelay_2_SBDTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook and a Duration instance (using the constructor that accepts a long)
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration delay = new Duration(TimeUnit.SECONDS.toMillis(5)); // 5 seconds expressed in milliseconds

        // Act: set the delay on the hook
        hook.setDelay(delay);

        // Assert: the private 'delay' field should now reference the same Duration object
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Duration storedDelay = (Duration) delayField.get(hook);
        assertSame(
                "The delay field should contain the exact Duration instance passed to setDelay()",
                delay,
                storedDelay
        );
    }
}
