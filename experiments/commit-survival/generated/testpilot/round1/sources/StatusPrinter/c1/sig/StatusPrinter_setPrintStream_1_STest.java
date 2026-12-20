package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_STest {

    @Test
    public void testSetPrintStream() {
        // Capture the original stream so we can restore it after the test
        PrintStream original = StatusPrinter.getPrintStream();

        // Prepare a custom PrintStream that writes into a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customStream = new PrintStream(baos);
        try {
            // Install the custom stream
            StatusPrinter.setPrintStream(customStream);

            // Build a simple status manager that returns a single ErrorStatus
            Context mockContext = Mockito.mock(Context.class);
            Status testStatus = new ErrorStatus("test-message-123", mockContext);
            @SuppressWarnings("unchecked")
            List<Status> statusList = Collections.singletonList(testStatus);
            StatusManager mockManager = Mockito.mock(StatusManager.class);
            Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the printer – it should write to our custom stream
            StatusPrinter.print(mockManager);
            customStream.flush();

            // Verify that the output contains the message we supplied
            String output = baos.toString();
            assertTrue("Output should contain the test status message", output.contains("test-message-123"));
        } finally {
            // Restore the original stream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(original);
        }
    }
}
