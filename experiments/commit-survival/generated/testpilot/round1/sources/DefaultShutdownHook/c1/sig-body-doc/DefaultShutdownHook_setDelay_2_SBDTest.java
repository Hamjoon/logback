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
        // Arrange: create a hook and a non‑null Duration instance
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration fiveSeconds = new Duration(5, TimeUnit.SECONDS);

        // Act: set the delay to a concrete value
        hook.setDelay(fiveSeconds);

        // Assert: the private field "delay" now holds the same instance
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object storedDelay = delayField.get(hook);
        assertSame("Delay should be set to the provided Duration instance", fiveSeconds, storedDelay);

        // Act: set the delay to null
        hook.setDelay(null);

        // Assert: the private field is now null
        assertNull("Delay should be null after setting null", delayField.get(hook));
    }
}
