package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultShutdownHook_setDelay_2_SDTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create a hook instance and a Duration to set
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = Duration.buildByMilliseconds(1234L);

        // Act: set the delay
        hook.setDelay(expectedDelay);

        // Assert: the private field 'delay' now holds the same Duration instance
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object actual = delayField.get(hook);
        assertNotNull("Delay field should not be null after setDelay", actual);
        assertTrue("Delay field should be of type Duration", actual instanceof Duration);
        assertEquals("Delay field should contain the Duration that was set", expectedDelay, actual);
    }
}
