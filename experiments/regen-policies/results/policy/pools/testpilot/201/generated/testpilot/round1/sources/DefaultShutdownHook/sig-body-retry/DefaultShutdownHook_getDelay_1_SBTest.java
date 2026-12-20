package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.TimeUnit;

public class DefaultShutdownHook_getDelay_1_SBTest {

    @Test
    public void testGetDelay() {
        // Arrange: create a Duration instance (milliseconds) and a DefaultShutdownHook,
        // then set the delay on the hook
        Duration expectedDelay = new Duration(TimeUnit.SECONDS.toMillis(5));
        DefaultShutdownHook hook = new DefaultShutdownHook();
        hook.setDelay(expectedDelay);

        // Act: retrieve the delay from the hook
        Duration actualDelay = hook.getDelay();

        // Assert: the returned Duration should be the same instance that was supplied
        assertThat(actualDelay, Matchers.sameInstance(expectedDelay));
    }
}
