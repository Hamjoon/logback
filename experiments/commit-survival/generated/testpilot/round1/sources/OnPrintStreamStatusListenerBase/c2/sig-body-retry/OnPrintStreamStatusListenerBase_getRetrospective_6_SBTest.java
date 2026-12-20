package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    /**
     * Concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * required for testing. It supplies a {@link PrintStream} and exposes the
     * protected {@code setRetrospectiveThreshold} method as a public one.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // For the purpose of the test any PrintStream works; System.out is convenient.
            return System.out;
        }

        /** Expose the protected setter so the test can change the threshold. */
        public void setRetrospectiveThresholdPublic(long threshold) {
            super.setRetrospectiveThreshold(threshold);
        }
    }

    @Test
    public void testGetRetrospective() {
        // Create a concrete instance of the abstract base class
        TestListener listener = new TestListener();

        // Verify the default retrospective threshold (should be 0)
        assertEquals("Default retrospective threshold should be 0", 0L, listener.getRetrospective());

        // Change the retrospective threshold using the exposed setter
        long newThreshold = 12345L;
        listener.setRetrospectiveThresholdPublic(newThreshold);

        // Verify that getRetrospective returns the value that was set
        assertEquals("Retrospective threshold should reflect the value set via setter",
                newThreshold, listener.getRetrospective());
    }
}
