package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultShutdownHook_getDelay_1_STest {

    @Test
    public void testGetDelay() {
        // Arrange: create a Duration instance that will be used as the delay
        Duration expectedDelay = new Duration(5_000L); // 5 seconds

        // Act: instantiate the hook with the expected delay and retrieve it
        DefaultShutdownHook hook = new DefaultShutdownHook(expectedDelay);
        Duration actualDelay = hook.getDelay();

        // Assert: the returned Duration should be the same object (or at least equal in value)
        assertSame("The returned Duration should be the same instance supplied to the constructor", 
                   expectedDelay, actualDelay);
        // Additionally verify that the millisecond values match, guarding against a possible copy
        assertEquals("The millisecond value of the delay should match the expected value",
                     expectedDelay.getMilliseconds(),
                     actualDelay.getMilliseconds());
    }
}
