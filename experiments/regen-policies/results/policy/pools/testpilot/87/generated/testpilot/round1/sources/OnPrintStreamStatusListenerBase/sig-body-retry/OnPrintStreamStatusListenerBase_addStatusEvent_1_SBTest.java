package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#addStatusEvent(Status)}.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_SBTest {

    /**
     * Verifies that {@code addStatusEvent} does nothing when the listener is not started,
     * and that it forwards the status to {@code print(Status)} once the listener has been started.
     */
    @Test
    public void testAddStatusEvent() {
        // --------------------------------------------------------------------
        // Arrange – a concrete subclass that records calls to the protected print()
        // --------------------------------------------------------------------
        class TestListener extends OnPrintStreamStatusListenerBase {
            boolean printed = false;
            Status printedStatus = null;

            @Override
            protected void print(Status status) {
                printed = true;
                printedStatus = status;
            }

            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream; the test does not rely on its output.
                return System.out;
            }
        }

        TestListener listener = new TestListener();

        // --------------------------------------------------------------------
        // Act & Assert – not started: addStatusEvent must NOT invoke print()
        // --------------------------------------------------------------------
        Status statusBeforeStart = new InfoStatus("not started", listener);
        listener.addStatusEvent(statusBeforeStart);
        assertFalse("print() should not be called before start()", listener.printed);
        assertNull("no status should be recorded before start()", listener.printedStatus);

        // --------------------------------------------------------------------
        // Act – start the listener and add a status
        // --------------------------------------------------------------------
        listener.start(); // sets isStarted = true
        Status statusAfterStart = new InfoStatus("started", listener);
        listener.addStatusEvent(statusAfterStart);

        // --------------------------------------------------------------------
        // Assert – print() must have been called exactly once with the given status
        // --------------------------------------------------------------------
        assertTrue("print() should be called after start()", listener.printed);
        assertSame("print() should receive the exact status object", statusAfterStart, listener.printedStatus);
    }
}
