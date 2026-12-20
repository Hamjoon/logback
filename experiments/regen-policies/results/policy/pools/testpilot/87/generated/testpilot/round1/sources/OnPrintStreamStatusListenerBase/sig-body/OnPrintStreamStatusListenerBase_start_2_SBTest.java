package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBTest {

    // Simple concrete subclass that records whether retrospectivePrint() was invoked
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean retrospectiveInvoked = false;

        @Override
        protected void retrospectivePrint() {
            retrospectiveInvoked = true;
        }

        void setRetrospectiveThreshold(int threshold) {
            this.retrospectiveThresold = threshold; // field name in Logback source
        }

        boolean wasRetrospectiveInvoked() {
            return retrospectiveInvoked;
        }
    }

    @Test
    public void testStart() {
        // Scenario 1: threshold > 0 → retrospectivePrint() should be called
        TestListener listenerWithPrint = new TestListener();
        listenerWithPrint.setRetrospectiveThreshold(5);
        listenerWithPrint.start();

        assertTrue("Listener should be marked as started", listenerWithPrint.isStarted);
        assertTrue("retrospectivePrint() must be invoked when threshold > 0",
                listenerWithPrint.wasRetrospectiveInvoked());

        // Scenario 2: threshold <= 0 → retrospectivePrint() must NOT be called
        TestListener listenerWithoutPrint = new TestListener();
        listenerWithoutPrint.setRetrospectiveThreshold(0);
        listenerWithoutPrint.start();

        assertTrue("Listener should be marked as started", listenerWithoutPrint.isStarted);
        assertFalse("retrospectivePrint() must NOT be invoked when threshold <= 0",
                listenerWithoutPrint.wasRetrospectiveInvoked());
    }
}
