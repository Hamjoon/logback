package ch.qos.logback.core.util;

import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusManagerImpl;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_STest {

    @Test
    public void testSetPrintStream() throws Exception {
        // Capture the original PrintStream so we can restore it after the test
        PrintStream originalPrintStream = System.out;

        // Prepare a custom PrintStream that writes into a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPrintStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // Install the custom PrintStream
        StatusPrinter.setPrintStream(customPrintStream);
        try {
            // Build a simple StatusManager with a single error status
            StatusManager statusManager = new StatusManagerImpl();
            statusManager.add(new ErrorStatus("my error message", null));

            // Invoke the printer – it should write to our custom stream
            StatusPrinter.print(statusManager);

            // Convert the captured output to a string
            String output = baos.toString(StandardCharsets.UTF_8.name());

            // Verify that the output contains the message we added
            assertThat(output, containsString("my error message"));
        } finally {
            // Restore the original PrintStream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(originalPrintStream);
        }
    }
}
