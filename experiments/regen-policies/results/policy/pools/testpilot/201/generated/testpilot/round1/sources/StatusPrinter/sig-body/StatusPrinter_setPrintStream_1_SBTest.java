package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_SBTest {

    @Test
    public void testSetPrintStream() {
        // Capture the original PrintStream so we can restore it after the test.
        PrintStream original = StatusPrinter.getPrintStream();

        // Prepare a custom PrintStream that writes into a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos, true);

        try {
            // Install the custom PrintStream.
            StatusPrinter.setPrintStream(custom);

            // Build a simple context with a single INFO status.
            ContextBase ctx = new ContextBase();
            ctx.getStatusManager().add(new InfoStatus("test-message-123", ctx));

            // Invoke the printer – it should write to our custom stream.
            StatusPrinter.print(ctx);

            // Flush to make sure all data is written to the byte array.
            custom.flush();

            String output = baos.toString("UTF-8");
            // Verify that the output contains the message we added.
            assertTrue("Output should contain the status message", output.contains("test-message-123"));
        } catch (Exception e) {
            // Any unexpected exception should cause the test to fail.
            throw new AssertionError("Unexpected exception during test", e);
        } finally {
            // Restore the original PrintStream to avoid side‑effects for other tests.
            StatusPrinter.setPrintStream(original);
            // Close the custom stream.
            custom.close();
        }
    }
}
