package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests {@link StatusPrinter#printInCaseOfErrorsOrWarnings(Context, long)}.
 * The test verifies that a warning (or error) status whose timestamp is
 * greater than or equal to the supplied threshold triggers output, while
 * a list containing only informational statuses produces no output.
 */
public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Preserve the original System.out so we can restore it after the test.
        PrintStream originalOut = System.out;
        try {
            // -----------------------------------------------------------------
            // Set up mocks for Context, StatusManager and Status objects.
            // -----------------------------------------------------------------
            Context context = Mockito.mock(Context.class);
            StatusManager statusManager = Mockito.mock(StatusManager.class);
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);

            long threshold = System.currentTimeMillis();

            // A warning status that should be printed.
            Status warningStatus = Mockito.mock(Status.class);
            Mockito.when(warningStatus.getLevel()).thenReturn(Status.WARN);
            Mockito.when(warningStatus.getMessage()).thenReturn("test warning");
            Mockito.when(warningStatus.getTimestamp()).thenReturn(threshold + 10);
            // StatusPrinter ultimately calls toString() when printing.
            Mockito.when(warningStatus.toString()).thenReturn("WARN test warning");

            // An informational status that should *not* trigger printing.
            Status infoStatus = Mockito.mock(Status.class);
            Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
            Mockito.when(infoStatus.getMessage()).thenReturn("info message");
            Mockito.when(infoStatus.getTimestamp()).thenReturn(threshold + 10);
            Mockito.when(infoStatus.toString()).thenReturn("INFO info message");

            // -----------------------------------------------------------------
            // Scenario 1 – list contains a warning → output is produced.
            // -----------------------------------------------------------------
            List<Status> mixedList = Arrays.asList(infoStatus, warningStatus);
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(mixedList);

            ByteArrayOutputStream outContent = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outContent));

            StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);

            String output = outContent.toString();
            assertThat(output, Matchers.containsString("WARN"));
            assertThat(output, Matchers.containsString("test warning"));

            // -----------------------------------------------------------------
            // Scenario 2 – list contains only INFO → no output.
            // -----------------------------------------------------------------
            outContent.reset();
            List<Status> infoOnly = Collections.singletonList(infoStatus);
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(infoOnly);

            StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);

            String output2 = outContent.toString();
            assertTrue("Expected no output for INFO‑only list", output2.trim().isEmpty());

        } finally {
            // Restore the original System.out regardless of test outcome.
            System.setOut(originalOut);
        }
    }
}
