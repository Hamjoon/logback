package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#stop()} implementation.
 */
public class SiftingAppenderBase_stop_9_SBTest {

    /**
     * Concrete subclass exposing the protected {@code appenderTracker} so that we can
     * inject mock appenders for the test.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // Minimal real appender – never used in this test.
            AppenderBase<Object> dummy = new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
            dummy.start();
            return dummy;
        }

        /** Required abstract method in newer Logback versions. */
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test we never consider an event to mark the end of life.
            return false;
        }

        /** Helper to add a mock appender to the internal tracker. */
        void addMockAppender(Appender<Object> appender) {
            // The AppenderTracker API provides addIfAbsent for registering an appender.
            this.appenderTracker.addIfAbsent(appender);
        }
    }

    @Test
    public void testStop() {
        // --------------------------------------------------------------------
        // 1. Verify that stop() does nothing when the appender has not been started.
        // --------------------------------------------------------------------
        TestSiftingAppender sut = new TestSiftingAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockBeforeStart = (Appender<Object>) Mockito.mock(Appender.class);
        sut.addMockAppender(mockBeforeStart);

        // invoke stop() while not started – should return early and not touch the mock
        sut.stop();
        Mockito.verify(mockBeforeStart, Mockito.never()).stop();

        // --------------------------------------------------------------------
        // 2. Verify that after the appender is started, stop() stops every tracked appender.
        // --------------------------------------------------------------------
        // Reset verification state
        Mockito.reset(mockBeforeStart);

        // start the sifting appender
        sut.start();
        assertTrue("SiftingAppenderBase should be started", sut.isStarted());

        // add a second mock appender after start
        @SuppressWarnings("unchecked")
        Appender<Object> mockAfterStart = (Appender<Object>) Mockito.mock(Appender.class);
        sut.addMockAppender(mockAfterStart);

        // call stop() – now both mockBeforeStart and mockAfterStart must receive stop()
        sut.stop();

        // both mocks should have been stopped exactly once
        Mockito.verify(mockBeforeStart, Mockito.times(1)).stop();
        Mockito.verify(mockAfterStart, Mockito.times(1)).stop();

        // after stop the sifting appender must be marked as not started
        assertFalse("SiftingAppenderBase should be stopped", sut.isStarted());
    }
}
