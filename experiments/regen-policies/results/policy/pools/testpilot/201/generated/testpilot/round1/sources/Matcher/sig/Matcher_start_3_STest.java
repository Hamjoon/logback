package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_start_3_STest {

    /**
     * A minimal concrete implementation of {@link Matcher} that records whether
     * {@code startInternal()} has been invoked.
     */
    private static class TestMatcher extends Matcher {
        private boolean startInternalCalled = false;

        @Override
        protected void startInternal() {
            startInternalCalled = true;
        }

        @Override
        protected void stopInternal() {
            // no‑op for this test
        }

        boolean wasStartInternalCalled() {
            return startInternalCalled;
        }

        void resetStartInternalFlag() {
            startInternalCalled = false;
        }
    }

    @Test
    public void testStart() {
        TestMatcher matcher = new TestMatcher();

        // initially the matcher must not be started
        assertFalse("Matcher should not be started before start() is called", matcher.isStarted());

        // first start() should invoke startInternal() and set the started flag
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());
        assertTrue("startInternal() should have been called on first start()", matcher.wasStartInternalCalled());

        // reset the flag and invoke start() again – startInternal() must NOT be called again
        matcher.resetStartInternalFlag();
        matcher.start();
        assertTrue("Matcher should remain started after second start()", matcher.isStarted());
        assertFalse("startInternal() must not be called on subsequent start()", matcher.wasStartInternalCalled());
    }
}
