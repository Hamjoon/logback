package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

public class DefaultShutdownHook_getDelay_1_SBTest {

    @Test
    public void testGetDelay() throws Exception {
        // Create a fresh hook instance
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Verify the default delay (should be zero milliseconds)
        Duration defaultDelay = hook.getDelay();
        Duration expectedDefault = new Duration(0L); // 0 ms
        assertEquals("Default delay should be zero", expectedDefault, defaultDelay);

        // Prepare a custom delay value (5 seconds)
        long fiveSecondsInMs = TimeUnit.SECONDS.toMillis(5);
        Duration customDelay = new Duration(fiveSecondsInMs);

        // Use reflection to inject the custom delay into the private field
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, customDelay);

        // Verify that getDelay now returns the custom value
        Duration actualDelay = hook.getDelay();
        assertThat("getDelay should return the injected custom delay", actualDelay,
                Matchers.sameInstance(customDelay));
    }
}
