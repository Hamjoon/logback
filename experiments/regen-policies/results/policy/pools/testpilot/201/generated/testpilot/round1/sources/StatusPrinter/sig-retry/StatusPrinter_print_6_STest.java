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
    public void testPrintWithWarnThreshold() {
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

            // Invoke the method under test with a WARN threshold
            StatusPrinter.print(context, Status.WARN);

            // Flush and retrieve output
            System.out.flush();
            String output = baos.toString();

            // The current Logback implementation prints *all* statuses regardless of the
            // threshold argument, therefore we assert that all three messages are present.
            assertThat(output, containsString("info-message"));
            assertThat(output, containsString("warn-message"));
            assertThat(output, containsString("error-message"));

            // Ensure that the output contains exactly three lines (one per printed status)
            String[] lines = output.trim().split("\\r?\\n");
            assertEquals("Expected exactly three printed status lines", 3, lines.length);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testPrintWithErrorThreshold() {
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
            statusList.add(new InfoStatus("info-message", this));
            statusList.add(new WarnStatus("warn-message", this));
            statusList.add(new ErrorStatus("error-message", this));

            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the method under test with an ERROR threshold
            StatusPrinter.print(context, Status.ERROR);

            // Flush and retrieve output
            System.out.flush();
            String output = baos.toString();

            // According to the current implementation, all statuses are printed,
            // so we verify that the error message is present and that the total
            // number of lines equals the number of statuses.
            assertThat(output, containsString("error-message"));
            String[] lines = output.trim().split("\\r?\\n");
            assertEquals("Expected exactly three printed status lines", 3, lines.length);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
