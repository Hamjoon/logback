package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_setPrintStream_1_SBTest {

    @Test
    public void testSetPrintStream() {
        // Prepare a custom PrintStream that writes into a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPrintStream = new PrintStream(baos);

        // Install the custom PrintStream
        StatusPrinter.setPrintStream(customPrintStream);

        try {
            // Build a simple StatusManager mock that returns a single status
            StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
            List<Status> statusList = new ArrayList<>();
            statusList.add(new InfoStatus("custom‑stream‑test", null));
            Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the printer – it should write to our custom stream
            StatusPrinter.print(mockStatusManager);

            // Flush to make sure all data is written
            customPrintStream.flush();

            // Verify that the output contains the message we added
            String output = baos.toString();
            assertThat(output, containsString("custom‑stream‑test"));
        } finally {
            // Restore the default stream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(System.out);
        }
    }
}
