package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_SBTest {

    /**
     * Simple concrete Matcher implementation used only for testing the stop() behaviour.
     */
    private static class DummyMatcher extends Matcher<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test.
            return false;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a matcher and start it so that the internal 'started' flag is true.
        DummyMatcher matcher = new DummyMatcher();
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Act: stop the matcher.
        matcher.stop();

        // Assert: the matcher must report that it is no longer started.
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());

        // Act again: calling stop a second time must be safe and leave the state unchanged.
        matcher.stop();
        assertFalse("Matcher should remain not started after a second stop()", matcher.isStarted());
    }
}
