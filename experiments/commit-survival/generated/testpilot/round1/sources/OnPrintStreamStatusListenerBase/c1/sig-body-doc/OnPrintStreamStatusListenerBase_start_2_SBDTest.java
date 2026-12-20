package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBDTest {

    /**
     * Concrete helper that records calls to {@code retrospectivePrint()} and
     * exposes the {@code isStarted} flag for verification.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        int retrospectivePrintCalls = 0;

        @Override
        protected void retrospectivePrint() {
            retrospectivePrintCalls++;
        }

        /** expose the protected {@code isStarted} flag */
        boolean isStarted() {
            return super.isStarted;
        }

        /** allow the test to set the retrospective threshold */
        void setRetrospectiveThreshold(int threshold) {
            this.retrospectiveThreshold = threshold;
        }
    }

    @Test
    public void testStart() {
        // Scenario 1: threshold <= 0 → retrospectivePrint must NOT be invoked
        TestListener listenerNoRetrospective = new TestListener();
        listenerNoRetrospective.setRetrospectiveThreshold(0);
        listenerNoRetrospective.start();

        assertTrue("Listener should be marked as started", listenerNoRetrospective.isStarted());
        assertEquals("retrospectivePrint must not be called when threshold is 0",
                0, listenerNoRetrospective.retrospectivePrintCalls);

        // Scenario 2: threshold > 0 → retrospectivePrint must be invoked exactly once
        TestListener listenerWithRetrospective = new TestListener();
        listenerWithRetrospective.setRetrospectiveThreshold(5);
        listenerWithRetrospective.start();

        assertTrue("Listener should be marked as started", listenerWithRetrospective.isStarted());
        assertEquals("retrospectivePrint must be called once when threshold > 0",
                1, listenerWithRetrospective.retrospectivePrintCalls);
    }
}
