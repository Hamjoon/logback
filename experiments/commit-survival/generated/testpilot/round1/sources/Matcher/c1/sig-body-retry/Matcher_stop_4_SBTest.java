package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.LifeCycleBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_SBTest {

    /**
     * Simple concrete Matcher used only for testing the {@code stop()} method.
     * It extends {@link LifeCycleBase} to obtain the {@code start()}, {@code stop()}
     * and {@code isStarted()} lifecycle methods.
     */
    private static class DummyMatcher extends LifeCycleBase implements Matcher {
        @Override
        public boolean matches(Object event) {
            // No real matching logic needed for this test.
            return false;
        }
    }

    @Test
    public void testStop() {
        DummyMatcher matcher = new DummyMatcher();

        // Ensure the matcher is started first so that stop() has an effect.
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Invoke the method under test.
        matcher.stop();

        // Verify that the internal started flag has been cleared.
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());
    }
}
