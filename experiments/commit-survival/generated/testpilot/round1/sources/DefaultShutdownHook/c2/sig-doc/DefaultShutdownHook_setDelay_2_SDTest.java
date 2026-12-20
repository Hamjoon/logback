package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultShutdownHook#setDelay(Duration)}.
 */
public class DefaultShutdownHook_setDelay_2_SDTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook and a non‑zero delay
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = Duration.buildBySeconds(7);

        // Act: set the delay
        hook.setDelay(expectedDelay);

        // Assert: the internal 'delay' field must now hold the same Duration instance.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        Duration actualDelay;
        try {
            // If a public getter is present, use it.
            actualDelay = (Duration) hook.getClass()
                                         .getMethod("getDelay")
                                         .invoke(hook);
        } catch (NoSuchMethodException e) {
            // No public getter – access the private field directly.
            Field delayField = hook.getClass().getDeclaredField("delay");
            delayField.setAccessible(true);
            actualDelay = (Duration) delayField.get(hook);
        }

        assertNotNull("Delay should not be null after setDelay", actualDelay);
        assertEquals("Delay set via setDelay(Duration) should be stored correctly",
                     expectedDelay, actualDelay);
    }
}
