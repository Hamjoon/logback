package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#addStatusEvent(Status)}.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() throws Exception {
        // Capture the output that the listener would write to a PrintStream
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream fakePrintStream = new PrintStream(captured, true, "UTF-8");

        // Create a concrete instance of the (normally abstract) base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // The abstract method must be implemented; we simply return the protected field.
            @Override
            protected PrintStream getPrintStream() {
                return ps;
            }
        };

        // Inject our fake PrintStream via reflection (the field is protected in the real class)
        java.lang.reflect.Field psField = OnPrintStreamStatusListenerBase.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, fakePrintStream);

        // 1) When the listener has not been started, nothing should be printed
        listener.addStatusEvent(new InfoStatus("message before start", listener));
        assertEquals("No output expected before start()", "", captured.toString().trim());

        // 2) Start the listener – this flips the internal 'started' flag
        ((LifeCycle) listener).start();

        // 3) Add a status event after start – the message should appear in the captured output
        String testMessage = "message after start";
        listener.addStatusEvent(new InfoStatus(testMessage, listener));

        String output = captured.toString();
        assertThat("Output should contain the status message after start()", output,
                Matchers.containsString(testMessage));
    }
}
