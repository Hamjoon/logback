package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_addStatusEvent_1_SBTest {

    /**
     * Verifies that {@code addStatusEvent(Status)} does nothing when the listener
     * has not been started and delegates to {@code print(Status)} after it has
     * been started.
     */
    @Test
    public void testAddStatusEvent() {
        // ----- arrange -------------------------------------------------------
        // concrete subclass that records the status passed to print(...)
        class TestListener extends OnPrintStreamStatusListenerBase {
            Status printedStatus = null;

            @Override
            protected void print(Status status) {
                this.printedStatus = status;
            }
        }

        TestListener listener = new TestListener();
        Status testStatus = new Status(Status.ERROR, "test message");

        // ----- act & assert (listener not started) ---------------------------
        listener.addStatusEvent(testStatus);
        // print should not have been invoked
        assertNull("print should not be called before start()", listener.printedStatus);

        // ----- act & assert (listener started) --------------------------------
        // start the listener (LifeCycle.start() sets isStarted = true)
        ((LifeCycle) listener).start();

        listener.addStatusEvent(testStatus);
        // now print should have been invoked with the same status instance
        assertSame("print should be called with the provided status after start()", testStatus,
                listener.printedStatus);
    }
}
