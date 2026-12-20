package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBDTest {

    /**
     * A concrete subclass that records whether {@code retrospectivePrint()} was invoked.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean retrospectivePrinted = false;

        @Override
        protected void retrospectivePrint() {
            // Instead of performing the real printing, just record that the method was called.
            retrospectivePrinted = true;
        }

        /** expose the protected {@code isStarted} flag for assertions */
        boolean isStarted() {
            return super.isStarted;
        }

        /** allow the test to set the protected {@code retrospectiveThresold} field */
        void setRetrospectiveThreshold(int threshold) {
            this.retrospectiveThresold = threshold;
        }

        /** expose whether {@code retrospectivePrint()} was called */
        boolean isRetrospectivePrinted() {
            return retrospectivePrinted;
        }
    }

    @Test
    public void testStart() {
        // Scenario 1: retrospective threshold <= 0 → retrospectivePrint should NOT be called.
        TestListener listenerNoPrint = new TestListener();
        listenerNoPrint.setRetrospectiveThreshold(0);
        listenerNoPrint.start();
        assertTrue("Listener should be marked as started", listenerNoPrint.isStarted());
        assertFalse("retrospectivePrint must NOT be invoked when threshold <= 0",
                listenerNoPrint.isRetrospectivePrinted());

        // Scenario 2: retrospective threshold > 0 → retrospectivePrint should be called.
        TestListener listenerWithPrint = new TestListener();
        listenerWithPrint.setRetrospectiveThreshold(10);
        listenerWithPrint.start();
        assertTrue("Listener should be marked as started", listenerWithPrint.isStarted());
        assertTrue("retrospectivePrint must be invoked when threshold > 0",
                listenerWithPrint.isRetrospectivePrinted());
    }
}
