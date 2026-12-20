package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the {@link OnPrintStreamStatusListenerBase#start()} method.
 * The test verifies that:
 * <ul>
 *   <li>The listener is marked as started.</li>
 *   <li>If {@code retrospectiveThresold} is greater than zero, {@code retrospectivePrint()}
 *       is invoked.</li>
 *   <li>If {@code retrospectiveThresold} is zero, {@code retrospectivePrint()} is not invoked.</li>
 * </ul>
 */
public class OnPrintStreamStatusListenerBase_start_2_SBDTest {

    /**
     * Concrete test implementation that records whether {@code retrospectivePrint()}
     * has been called.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean retrospectivePrintCalled = false;

        /** Allows the test to set the retrospective threshold. */
        void setRetrospectiveThreshold(int threshold) {
            this.retrospectiveThresold = threshold;
        }

        /** Exposes the flag for verification. */
        boolean wasRetrospectivePrintCalled() {
            return retrospectivePrintCalled;
        }

        // Overriding the hook methods – the @Override annotation is omitted
        // because the corresponding methods in the superclass are not declared
        // as abstract in all Logback versions.
        protected void retrospectivePrint() {
            retrospectivePrintCalled = true;
            // No actual printing – we only need to know that the method was invoked.
        }

        protected PrintStream getPrintStream() {
            // Use a dummy stream to avoid cluttering the console.
            return new PrintStream(new ByteArrayOutputStream());
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // Scenario 1: retrospectiveThresold > 0  → retrospectivePrint() should run
        // --------------------------------------------------------------------
        TestListener listenerWithThreshold = new TestListener();
        listenerWithThreshold.setRetrospectiveThreshold(5); // any positive value
        listenerWithThreshold.start();

        assertTrue("Listener should be marked as started", listenerWithThreshold.isStarted());
        assertTrue("retrospectivePrint() must be invoked when threshold > 0",
                listenerWithThreshold.wasRetrospectivePrintCalled());

        // --------------------------------------------------------------------
        // Scenario 2: retrospectiveThresold == 0  → retrospectivePrint() must NOT run
        // --------------------------------------------------------------------
        TestListener listenerWithoutThreshold = new TestListener();
        listenerWithoutThreshold.setRetrospectiveThreshold(0);
        listenerWithoutThreshold.start();

        assertTrue("Listener should be marked as started", listenerWithoutThreshold.isStarted());
        assertFalse("retrospectivePrint() must NOT be invoked when threshold == 0",
                listenerWithoutThreshold.wasRetrospectivePrintCalled());
    }
}
