package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultShutdownHook_setDelay_2_SBTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create the hook and a Duration instance
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = new Duration(5_000L); // 5 seconds

        // Act: set the delay
        hook.setDelay(expectedDelay);

        // Assert: the private field "delay" should now reference the same Duration object
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object actualDelay = delayField.get(hook);

        assertSame("The delay field should reference the Duration passed to setDelay()", 
                   expectedDelay, actualDelay);
    }
}
