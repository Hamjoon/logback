package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusImpl;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_STest {

    @Test
    public void testSetPrintStream() {
        // Capture the original stream so we can restore it after the test
        PrintStream original = System.out;

        // Prepare a custom stream that writes into a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customStream = new PrintStream(baos);
        try {
            // Install the custom stream
            StatusPrinter.setPrintStream(customStream);

            // Use a real Status implementation instead of a mock – this guarantees
            // that StatusPrinter will render the message via getMessage().
            Status realStatus = new StatusImpl(Status.Level.INFO, "hello-status", null);

            // Mock a StatusManager that returns the real status
            StatusManager mockManager = Mockito.mock(StatusManager.class);
            List<Status> statusList = Collections.singletonList(realStatus);
            Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the printer – it should write to our custom stream
            StatusPrinter.print(mockManager);
            customStream.flush();

            // Verify that the output contains the message from the status
            String output = baos.toString();
            assertThat(output, Matchers.containsString("hello-status"));
        } finally {
            // Restore the original print stream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(original);
        }
    }
}
