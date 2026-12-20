package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code addStatusEvent(Status)} method of {@link OnPrintStreamStatusListenerBase}.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Capture the output that the listener writes to.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);

        // Create a concrete instance of the (normally abstract) base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // The listener will write to this PrintStream.
                return ps;
            }
        };

        // -----------------------------------------------------------------
        // 1. Add a status before the listener is started – it should be
        //    buffered and NOT printed immediately.
        // -----------------------------------------------------------------
        Status first = new InfoStatus("msg1", this);
        listener.addStatusEvent(first);
        assertEquals("No output expected before start()", "", baos.toString().trim());

        // -----------------------------------------------------------------
        // 2. Start the listener – buffered statuses must now be printed.
        // -----------------------------------------------------------------
        listener.start();
        assertTrue("Listener should be started", listener.isStarted());

        String afterStart = baos.toString();
        assertThat("Buffered status should be printed after start",
                afterStart, Matchers.containsString("msg1"));

        // -----------------------------------------------------------------
        // 3. Add another status after the listener has been started – it must be
        //    printed immediately.
        // -----------------------------------------------------------------
        Status second = new InfoStatus("msg2", this);
        listener.addStatusEvent(second);

        String finalOutput = baos.toString();
        assertThat("Both statuses must be present in the final output",
                finalOutput, Matchers.allOf(
                        Matchers.containsString("msg1"),
                        Matchers.containsString("msg2")
                ));
    }
}
