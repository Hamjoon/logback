package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import java.util.concurrent.TimeUnit;

public class DefaultShutdownHook_getDelay_1_SBTest {

    @Test
    public void testGetDelay() {
        // Arrange: create a hook and a known delay
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = new Duration(5, TimeUnit.SECONDS);
        // The DefaultShutdownHook API provides a setter for the delay.
        hook.setDelay(expectedDelay);

        // Act: retrieve the delay via the method under test
        Duration actualDelay = hook.getDelay();

        // Assert: the returned Duration should be the same instance (or at least equal in value)
        // Using getMilliseconds() for a value‑based comparison because Duration does not
        // override equals().
        assertThat(actualDelay.getMilliseconds(), is(expectedDelay.getMilliseconds()));
    }
}
