package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultShutdownHook_getDelay_1_STest {

    @Test
    public void testGetDelay() {
        // Arrange: create a Duration instance that will be used as the delay
        Duration expectedDelay = new Duration(5_000L); // 5 seconds

        // Act: instantiate the hook using the no‑arg constructor, set the delay,
        //      and then retrieve it
        DefaultShutdownHook hook = new DefaultShutdownHook();
        hook.setDelay(expectedDelay);
        Duration actualDelay = hook.getDelay();

        // Assert: the returned Duration should have the same millisecond value
        //         as the one we supplied. We use assertEquals on the value
        //         because the implementation may return a copy rather than the
        //         original instance.
        assertEquals("The millisecond value of the delay should match the expected value",
                     expectedDelay.getMilliseconds(),
                     actualDelay.getMilliseconds());
    }
}
