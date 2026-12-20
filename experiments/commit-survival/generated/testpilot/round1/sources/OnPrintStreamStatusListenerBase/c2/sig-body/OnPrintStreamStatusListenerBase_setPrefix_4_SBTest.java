package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setPrefix(String)}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_SBTest {

    /**
     * Verifies that the prefix set via {@code setPrefix} is actually written
     * to the underlying {@link PrintStream} when a status event is processed.
     */
    @Test
    public void testSetPrefix() {
        // Capture output in a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true);

        // Concrete listener that simply uses the base implementation
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // No additional behaviour required
        };
        // Configure the listener to write to our PrintStream
        listener.setOut(ps);

        // Set a distinctive prefix
        String prefix = ">>> ";
        listener.setPrefix(prefix);

        // Mock a Status object – only getMessage() is needed for the test
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.getMessage()).thenReturn("test-message");

        // Trigger the listener
        listener.addStatusEvent(mockStatus);
        ps.flush();

        // Verify that the output starts with the prefix followed by the message
        String output = baos.toString().trim(); // trim to remove trailing newline
        assertThat("Output should start with the configured prefix",
                output, Matchers.startsWith(prefix + "test-message"));
    }
}
