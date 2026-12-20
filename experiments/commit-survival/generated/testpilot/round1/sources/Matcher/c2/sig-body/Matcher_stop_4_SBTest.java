package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_SBTest {

    @Test
    public void testStop() {
        // Create a concrete Matcher instance via an anonymous subclass.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test.
                return false;
            }
        };

        // Initially the matcher should not be started.
        assertFalse("Matcher should be stopped before start()", matcher.isStarted());

        // Start the matcher and verify the state.
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Invoke stop() and verify that the internal started flag is cleared.
        matcher.stop();
        assertFalse("Matcher should be stopped after stop()", matcher.isStarted());

        // Calling stop() again should leave the matcher stopped (idempotent).
        matcher.stop();
        assertFalse("Matcher should remain stopped after a second stop()", matcher.isStarted());
    }
}
