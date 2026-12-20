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
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code setPrefix(String)} method of {@link OnPrintStreamStatusListenerBase}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_SBTest {

    @Test
    public void testSetPrefix() {
        // Capture the output that the listener writes.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // The base class may use the internal field; we also expose it via the
                // overridden method to be safe.
                return ps;
            }
        };

        // Ensure the listener knows which PrintStream to use.
        listener.setPrintStream(ps);

        // Set a custom prefix and verify that it is stored.
        String prefix = "TEST-PREFIX: ";
        listener.setPrefix(prefix);

        // Emit a status event; the listener should write the prefix followed by the message.
        Status status = new InfoStatus("sample message", this);
        listener.addStatusEvent(status);
        ps.flush();

        // Convert the captured output to a string.
        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8);

        // The output must start with the prefix we set.
        assertTrue("Output should start with the configured prefix", output.startsWith(prefix));

        // The actual message must appear after the prefix.
        assertThat(output, Matchers.containsString("sample message"));
    }
}
