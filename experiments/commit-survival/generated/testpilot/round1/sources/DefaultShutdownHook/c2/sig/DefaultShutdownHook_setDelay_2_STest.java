package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultShutdownHook_setDelay_2_STest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook and a Duration instance
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration delay = new Duration(5, "seconds");

        // Act: set the delay
        hook.setDelay(delay);

        // Assert: the private 'delay' field now holds the same Duration instance
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object stored = delayField.get(hook);

        assertNotNull("Delay field should not be null after setDelay", stored);
        assertTrue("Stored value should be a Duration", stored instanceof Duration);
        assertEquals("Stored delay should be equal to the one set", delay, stored);
    }
}
