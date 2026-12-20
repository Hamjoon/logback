package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DefaultShutdownHook_getDelay_1_SBTest {

    @Test
    public void testGetDelay() throws Exception {
        // Arrange: create a hook and inject a known delay via reflection
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = Duration.buildBySeconds(10);

        java.lang.reflect.Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, expectedDelay);

        // Act: retrieve the delay
        Duration actualDelay = hook.getDelay();

        // Assert: the returned delay should be the same instance we injected
        assertThat(actualDelay, Matchers.sameInstance(expectedDelay));
    }
}
