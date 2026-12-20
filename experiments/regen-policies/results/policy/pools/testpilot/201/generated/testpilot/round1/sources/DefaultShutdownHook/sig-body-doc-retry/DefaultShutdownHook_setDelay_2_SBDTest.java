package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link DefaultShutdownHook#setDelay(Duration)}.
 */
public class DefaultShutdownHook_setDelay_2_SBDTest {

    @Test
    public void testSetDelay() {
        // Arrange: create a hook and a non‑null Duration
        DefaultShutdownHook hook = new DefaultShutdownHook();
        // Duration constructor in this version accepts a single long (milliseconds)
        Duration fiveSeconds = new Duration(TimeUnit.SECONDS.toMillis(5));

        // Act: set the delay to a concrete value
        hook.setDelay(fiveSeconds);

        // Assert: the getter should return the same instance
        assertThat("Delay should be set to the provided Duration", hook.getDelay(),
                Matchers.sameInstance(fiveSeconds));

        // Act: set the delay to null
        hook.setDelay(null);

        // Assert: the getter should now return null
        assertNull("Delay should be null after setting null", hook.getDelay());
    }
}
