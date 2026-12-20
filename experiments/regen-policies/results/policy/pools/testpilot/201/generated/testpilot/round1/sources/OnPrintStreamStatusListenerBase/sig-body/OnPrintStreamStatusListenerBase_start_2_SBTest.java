package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBTest {

    /**
     * Verifies that {@link OnPrintStreamStatusListenerBase#start()} sets the
     * {@code isStarted} flag to {@code true} and invokes {@code retrospectivePrint()}
     * only when the {@code retrospectiveThreshold} is greater than zero.
     */
    @Test
    public void testStart() {
        // Listener with a positive retrospective threshold – retrospectivePrint() must be called.
        TestListener positiveThresholdListener = new TestListener(5);
        positiveThresholdListener.start();
        assertTrue("Listener should be marked as started", positiveThresholdListener.isStarted());
        assertTrue("retrospectivePrint() should have been invoked for positive threshold",
                positiveThresholdListener.wasRetrospectiveCalled());

        // Listener with a non‑positive retrospective threshold – retrospectivePrint() must NOT be called.
        TestListener zeroThresholdListener = new TestListener(0);
        zeroThresholdListener.start();
        assertTrue("Listener should be marked as started", zeroThresholdListener.isStarted());
        assertFalse("retrospectivePrint() should NOT have been invoked for zero threshold",
                zeroThresholdListener.wasRetrospectiveCalled());
    }

    /**
     * Minimal concrete subclass that exposes the protected state of
     * {@link OnPrintStreamStatusListenerBase} and records whether
     * {@code retrospectivePrint()} was invoked.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final int threshold;
        private boolean retrospectiveCalled = false;

        TestListener(int retrospectiveThreshold) {
            this.threshold = retrospectiveThreshold;
            // Directly set the protected field defined in the superclass.
            this.retrospectiveThreshold = retrospectiveThreshold;
        }

        @Override
        protected void retrospectivePrint() {
            retrospectiveCalled = true;
        }

        /** Expose the protected {@code isStarted} flag for assertions. */
        boolean isStarted() {
            return super.isStarted;
        }

        /** Query whether {@code retrospectivePrint()} was executed. */
        boolean wasRetrospectiveCalled() {
            return retrospectiveCalled;
        }
    }
}
