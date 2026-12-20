package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setPrefix(String)}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_STest {

    @Test
    public void testSetPrefix() throws Exception {
        // Prepare a stream to capture the listener output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // Create a concrete instance of the (normally abstract) base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // No additional behaviour required for the test
        };

        // Inject the custom PrintStream and a test prefix
        listener.setPrintStream(ps);
        String testPrefix = "TEST-PREFIX: ";
        listener.setPrefix(testPrefix);

        // Start the listener so it becomes active
        listener.start();
        assertTrue("Listener should be started", listener.isStarted());

        // Emit a status event
        String msg = "sample status message";
        Status status = new InfoStatus(msg, listener);
        listener.addStatusEvent(status);

        // Stop the listener and flush the stream
        listener.stop();
        ps.flush();

        // Verify that the captured output contains the prefix followed by the message
        String output = baos.toString(StandardCharsets.UTF_8.name()).trim(); // trim removes trailing newline
        assertThat("Output should start with the configured prefix",
                output, startsWith(testPrefix));
        assertThat("Output should contain the original status message",
                output, containsString(msg));
    }
}
