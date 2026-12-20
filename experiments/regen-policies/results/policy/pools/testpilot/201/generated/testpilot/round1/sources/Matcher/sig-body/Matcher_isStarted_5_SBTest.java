package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_SBTest {

    /**
     * Simple concrete Matcher used only for testing the LifeCycle behaviour.
     */
    private static class DummyMatcher extends Matcher<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test.
            return false;
        }
    }

    @Test
    public void testIsStarted() {
        DummyMatcher matcher = new DummyMatcher();

        // Before any lifecycle call the matcher must report not started.
        assertFalse("Matcher should be not started initially", matcher.isStarted());

        // After start() it must report started.
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // After stop() it must report not started again.
        matcher.stop();
        assertFalse("Matcher should be not started after stop()", matcher.isStarted());
    }
}
