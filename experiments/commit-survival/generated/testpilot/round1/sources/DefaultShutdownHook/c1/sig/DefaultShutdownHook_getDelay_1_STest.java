package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultShutdownHook#getDelay()}.
 */
public class DefaultShutdownHook_getDelay_1_STest {

    @Test
    public void testGetDelay() throws Exception {
        // Arrange: create a hook instance and inject a known Duration via reflection
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expected = Duration.buildBySeconds(5); // 5‑second delay

        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, expected);

        // Act: retrieve the delay
        Duration actual = hook.getDelay();

        // Assert: the returned Duration is the one we injected
        assertSame("getDelay() should return the exact Duration instance that was set",
                expected, actual);
    }
}
