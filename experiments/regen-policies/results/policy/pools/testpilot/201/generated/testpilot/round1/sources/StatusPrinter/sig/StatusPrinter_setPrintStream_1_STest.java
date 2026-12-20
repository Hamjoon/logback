package ch.qos.logback.core.util;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.BufferedOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_STest {

    @Test
    public void testSetPrintStream() throws Exception {
        // Prepare a custom PrintStream that writes into a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPrintStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // Remember the original stream so we can restore it after the test.
        PrintStream originalPrintStream = new PrintStream(new BufferedOutputStream(System.out));

        // Switch the static PrintStream used by StatusPrinter.
        StatusPrinter.setPrintStream(customPrintStream);
        try {
            // Build a simple StatusManager with a single status entry.
            BasicStatusManager statusManager = new BasicStatusManager();
            statusManager.add(new Status(Status.INFO, "test-message-123"));

            // Invoke the printer – it should write to our custom stream.
            StatusPrinter.print(statusManager);

            // Verify that the output contains the expected message.
            String output = baos.toString(StandardCharsets.UTF_8.name());
            assertThat(output, Matchers.containsString("test-message-123"));
        } finally {
            // Restore the original PrintStream to avoid side‑effects for other tests.
            StatusPrinter.setPrintStream(originalPrintStream);
        }
    }
}
