package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBTest {

    /**
     * Verify that {@link OnPrintStreamStatusListenerBase#start()} sets the
     * {@code isStarted} flag and triggers {@code retrospectivePrint()} only when
     * {@code retrospectiveThresold} is greater than zero.
     */
    @Test
    public void testStart() {
        // Listener with a positive retrospective threshold – should invoke retrospectivePrint()
        TestListener positiveThresholdListener = new TestListener();
        positiveThresholdListener.retrospectiveThresold = 5; // > 0
        positiveThresholdListener.start();

        assertTrue("Listener should be started", positiveThresholdListener.isStarted());
        assertTrue("retrospectivePrint should have been called for positive threshold",
                positiveThresholdListener.retrospectivePrintCalled);

        // Listener with a zero retrospective threshold – should NOT invoke retrospectivePrint()
        TestListener zeroThresholdListener = new TestListener();
        zeroThresholdListener.retrospectiveThresold = 0; // not > 0
        zeroThresholdListener.start();

        assertTrue("Listener should be started", zeroThresholdListener.isStarted());
        assertFalse("retrospectivePrint should NOT have been called for zero threshold",
                zeroThresholdListener.retrospectivePrintCalled);
    }

    /**
     * Minimal concrete subclass that records whether {@code retrospectivePrint()}
     * was invoked and supplies a dummy {@code PrintStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        boolean retrospectivePrintCalled = false;

        @Override
        protected void retrospectivePrint() {
            retrospectivePrintCalled = true;
        }

        // Required abstract method – return any non‑null PrintStream.
        @Override
        protected PrintStream getPrintStream() {
            return System.out;
        }
    }
}
