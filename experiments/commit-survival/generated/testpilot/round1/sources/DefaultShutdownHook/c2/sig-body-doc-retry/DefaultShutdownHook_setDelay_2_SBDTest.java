package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

public class DefaultShutdownHook_setDelay_2_SBDTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook and a Duration instance
        DefaultShutdownHook hook = new DefaultShutdownHook();
        // Duration's constructor expects a single long value (milliseconds)
        Duration expectedDelay = new Duration(TimeUnit.SECONDS.toMillis(5));

        // Act: set the delay on the hook
        hook.setDelay(expectedDelay);

        // Assert: the private field 'delay' now holds the same instance
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object actualDelay = delayField.get(hook);
        assertSame(
            "The delay field should reference the Duration passed to setDelay()",
            expectedDelay,
            actualDelay
        );
    }
}
