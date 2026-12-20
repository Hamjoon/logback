package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class DefaultShutdownHook_getDelay_1_SBTest {

    @Test
    public void testGetDelay() {
        // Arrange: create a hook and a known delay (5 seconds = 5000 ms)
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration expectedDelay = new Duration(5_000L); // constructor expects milliseconds
        // The DefaultShutdownHook API provides a setter for the delay.
        hook.setDelay(expectedDelay);

        // Act: retrieve the delay via the method under test
        Duration actualDelay = hook.getDelay();

        // Assert: the returned Duration should be equal in value
        assertThat(actualDelay.getMilliseconds(), is(expectedDelay.getMilliseconds()));
    }
}
