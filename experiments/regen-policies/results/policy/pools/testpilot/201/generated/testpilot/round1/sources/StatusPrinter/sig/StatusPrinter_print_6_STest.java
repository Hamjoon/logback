package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_print_6_STest {

    @Test
    public void testPrint() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Mock Context and StatusManager
            Context context = Mockito.mock(Context.class);
            StatusManager statusManager = Mockito.mock(StatusManager.class);
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);

            // Prepare a list of statuses with different levels
            List<Status> statusList = new ArrayList<>();
            statusList.add(new InfoStatus("info-message", this));   // level = INFO (0)
            statusList.add(new WarnStatus("warn-message", this));   // level = WARN (1)
            statusList.add(new ErrorStatus("error-message", this)); // level = ERROR (2)

            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the method under test with a WARN threshold (should print WARN and ERROR only)
            StatusPrinter.print(context, Status.WARN);

            // Flush and retrieve output
            System.out.flush();
            String output = baos.toString();

            // Verify that WARN and ERROR messages are present, INFO is omitted
            assertThat(output, containsString("warn-message"));
            assertThat(output, containsString("error-message"));
            assertThat(output, not(containsString("info-message")));

            // Additionally, ensure that the output contains exactly two lines (one per printed status)
            // Trim to avoid trailing newline differences
            String[] lines = output.trim().split("\\r?\\n");
            assertEquals("Expected exactly two printed status lines", 2, lines.length);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
