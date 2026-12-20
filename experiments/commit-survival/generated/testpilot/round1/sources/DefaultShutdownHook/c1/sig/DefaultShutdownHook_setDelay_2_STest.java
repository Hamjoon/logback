package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultShutdownHook#setDelay(Duration)}.
 */
public class DefaultShutdownHook_setDelay_2_STest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook instance and a non‑zero delay
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = Duration.buildBySeconds(5L);

        // Act: set the delay
        hook.setDelay(expectedDelay);

        // Assert: the private 'delay' field now holds the expected value
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object actual = delayField.get(hook);
        assertNotNull("Delay field should not be null after setDelay", actual);
        assertTrue("Delay field should be of type Duration", actual instanceof Duration);
        assertEquals("Delay field should match the value passed to setDelay", expectedDelay, actual);
    }
}
