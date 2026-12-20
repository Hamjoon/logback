package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#setPrefix(String)}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_STest {

    /**
     * Verifies that the prefix set via {@code setPrefix} is actually used when the listener
     * prints a status message.
     */
    @Test
    public void testSetPrefix() {
        // Capture the output of the listener
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true);

        // Minimal concrete implementation of the abstract base class
        class TestListener extends OnPrintStreamStatusListenerBase {
            private final PrintStream stream;

            TestListener(PrintStream stream) {
                this.stream = stream;
            }

            @Override
            protected PrintStream getPrintStream() {
                return stream;
            }
        }

        TestListener listener = new TestListener(ps);
        // Initialise the listener (sets the internal output stream)
        listener.start();

        // Set a known prefix
        String prefix = ">>> ";
        listener.setPrefix(prefix);

        // Emit a status event – the listener should write it to the captured stream
        listener.addStatusEvent(new InfoStatus("test-message", listener));

        // Flush to make sure everything is written out
        ps.flush();

        String output = baos.toString();

        // The output must contain the prefix followed by the message
        assertTrue("Output should contain the configured prefix",
                output.contains(prefix));
        assertTrue("Output should contain the original message",
                output.contains("test-message"));
    }
}
