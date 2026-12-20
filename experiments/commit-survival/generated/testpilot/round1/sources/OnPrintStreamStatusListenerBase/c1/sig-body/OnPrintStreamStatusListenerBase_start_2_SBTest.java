package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBTest {

    @Test
    public void testStart() {
        // ----- scenario 1 : retrospectiveThreshold > 0  -----
        TestListener listenerWithRetrospective = new TestListener();
        listenerWithRetrospective.setRetrospectiveThreshold(5); // > 0
        listenerWithRetrospective.start();

        // verify that the lifecycle flag is set
        assertTrue("Listener should be marked as started", listenerWithRetrospective.isStarted());
        // verify that retrospectivePrint() was invoked
        assertTrue("retrospectivePrint should have been called when threshold > 0",
                listenerWithRetrospective.isRetrospectivePrintCalled());

        // ----- scenario 2 : retrospectiveThreshold <= 0  -----
        TestListener listenerWithoutRetrospective = new TestListener();
        listenerWithoutRetrospective.setRetrospectiveThreshold(0); // not > 0
        listenerWithoutRetrospective.start();

        // verify that the lifecycle flag is set
        assertTrue("Listener should be marked as started", listenerWithoutRetrospective.isStarted());
        // verify that retrospectivePrint() was NOT invoked
        assertFalse("retrospectivePrint should NOT be called when threshold <= 0",
                listenerWithoutRetrospective.isRetrospectivePrintCalled());
    }

    /**
     * Minimal concrete subclass that exposes the protected state
     * and records whether {@code retrospectivePrint()} was invoked.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean retrospectivePrintCalled = false;

        @Override
        protected void retrospectivePrint() {
            retrospectivePrintCalled = true;
        }

        void setRetrospectiveThreshold(int threshold) {
            this.retrospectiveThreshold = threshold;
        }

        boolean isRetrospectivePrintCalled() {
            return retrospectivePrintCalled;
        }

        boolean isStarted() {
            return this.isStarted;
        }
    }
}
