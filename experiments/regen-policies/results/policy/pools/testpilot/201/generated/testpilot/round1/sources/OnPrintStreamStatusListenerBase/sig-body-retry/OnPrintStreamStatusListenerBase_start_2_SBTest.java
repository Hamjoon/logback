package ch.qos.logback.core.status;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link OnPrintStreamStatusListenerBase#start()}.
 */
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
        private final PrintStream dummyPrintStream;

        TestListener(int retrospectiveThreshold) {
            this.threshold = retrospectiveThreshold;
            // Use the public setter (if available) or the protected field directly.
            // The setter exists in recent Logback versions; otherwise the protected field is accessible.
            try {
                // Prefer the setter if it exists.
                this.getClass().getMethod("setRetrospectiveThreshold", int.class)
                        .invoke(this, retrospectiveThreshold);
            } catch (Exception e) {
                // Fallback to direct field access (protected) – this works because the test is in the same package.
                this.retrospectiveThreshold = retrospectiveThreshold;
            }
            // Provide a dummy PrintStream so that the abstract getPrintStream() can return it.
            this.dummyPrintStream = new PrintStream(new ByteArrayOutputStream());
        }

        @Override
        protected PrintStream getPrintStream() {
            return dummyPrintStream;
        }

        @Override
        protected void retrospectivePrint() {
            retrospectiveCalled = true;
        }

        /** Expose the public {@code isStarted()} method for assertions. */
        @Override
        public boolean isStarted() {
            return super.isStarted();
        }

        /** Query whether {@code retrospectivePrint()} was executed. */
        boolean wasRetrospectiveCalled() {
            return retrospectiveCalled;
        }
    }
}
