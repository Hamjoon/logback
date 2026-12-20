package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.PrintStream;

/**
 * Tests the {@code addStatusEvent(Status)} method of {@link OnPrintStreamStatusListenerBase}.
 * The method should do nothing when the listener is not started and should delegate to
 * {@code print(Status)} when it is started.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_SBTest {

    /**
     * A concrete implementation of {@link OnPrintStreamStatusListenerBase} that records
     * whether {@code print(Status)} was invoked and with which {@link Status} instance.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean printed = false;
        private Status printedStatus = null;

        @Override
        protected void print(Status status) {
            printed = true;
            printedStatus = status;
        }

        // Required abstract method – any PrintStream works for this test.
        @Override
        protected PrintStream getPrintStream() {
            return System.out;
        }

        boolean wasPrinted() {
            return printed;
        }

        Status getPrintedStatus() {
            return printedStatus;
        }
    }

    @Test
    public void testAddStatusEvent() {
        // create a listener instance
        TestListener listener = new TestListener();

        // a concrete Status implementation to be used for both checks
        Status status = new InfoStatus("test message", null);

        // 1) Listener not started – addStatusEvent must be a no‑op
        listener.addStatusEvent(status);
        assertFalse("print should not be called when listener is not started", listener.wasPrinted());

        // 2) Start the listener and invoke addStatusEvent again
        ((LifeCycle) listener).start();   // start() is defined by LifeCycle
        listener.addStatusEvent(status);
        assertTrue("print should be called after listener is started", listener.wasPrinted());
        assertThat("the printed status should be the one supplied", listener.getPrintedStatus(),
                Matchers.sameInstance(status));
    }
}
