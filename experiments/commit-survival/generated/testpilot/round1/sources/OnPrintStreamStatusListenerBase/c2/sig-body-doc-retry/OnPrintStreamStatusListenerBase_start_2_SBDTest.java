package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SBDTest {

    @Test
    public void testStart() {
        // Concrete subclass that records whether retrospectivePrint() is invoked
        class TestListener extends OnPrintStreamStatusListenerBase {
            boolean retrospectivePrintCalled = false;

            @Override
            protected void retrospectivePrint() {
                retrospectivePrintCalled = true;
            }

            // The abstract method required by OnPrintStreamStatusListenerBase
            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test; System.out is fine.
                return System.out;
            }
        }

        TestListener listener = new TestListener();

        // Set a positive retrospective threshold so that retrospectivePrint() should be called
        listener.retrospectiveThresold = 1;

        // Pre‑condition checks
        assertFalse("Listener should not be started before start()", listener.isStarted);
        assertFalse("retrospectivePrint should not have been called yet", listener.retrospectivePrintCalled);

        // Invoke the method under test
        listener.start();

        // Verify that start() marked the listener as started
        assertTrue("Listener should be marked as started after start()", listener.isStarted);
        // Verify that retrospectivePrint() was triggered because the threshold is > 0
        assertTrue("retrospectivePrint should be called when retrospectiveThresold > 0", listener.retrospectivePrintCalled);
    }
}
