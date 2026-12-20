package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code addStatusEvent(Status)} method of
 * {@link OnPrintStreamStatusListenerBase}.
 *
 * The method should do nothing when the listener is not started and should
 * delegate to {@code print(Status)} when it is started.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_SBTest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that records whether {@code print(Status)} was invoked and with which
     * {@link Status} instance.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        boolean printInvoked = false;
        Status printedStatus = null;

        @Override
        protected void print(Status status) {
            printInvoked = true;
            printedStatus = status;
        }

        // LifeCycle methods are inherited; we expose them for clarity.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testAddStatusEvent() {
        // Arrange: create a listener and a mock status object.
        TestListener listener = new TestListener();
        Status mockStatus = Mockito.mock(Status.class);

        // -----------------------------------------------------------------
        // 1. Listener not started – addStatusEvent must NOT invoke print().
        // -----------------------------------------------------------------
        listener.addStatusEvent(mockStatus);
        assertFalse("print should not be invoked when listener is not started",
                listener.printInvoked);
        assertNull("no status should be recorded when not started",
                listener.printedStatus);

        // -----------------------------------------------------------------
        // 2. Listener started – addStatusEvent must invoke print().
        // -----------------------------------------------------------------
        listener.start();               // sets isStarted = true
        // reset flags to isolate the second call
        listener.printInvoked = false;
        listener.printedStatus = null;

        listener.addStatusEvent(mockStatus);
        assertTrue("print should be invoked after listener is started",
                listener.printInvoked);
        assertSame("the status passed to print must be the same instance supplied",
                mockStatus, listener.printedStatus);
    }
}
