package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#printInCaseOfErrorsOrWarnings(Context, long)}.
 */
public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock Context with a mock StatusManager that holds
        // an ErrorStatus whose timestamp is the current time.
        // ------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        // the error status will receive the current timestamp at construction
        ErrorStatus errorStatus = new ErrorStatus("test error", null);

        // make the status manager return a list containing the error status
        Mockito.when(statusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(errorStatus));

        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(context.getName()).thenReturn("testContext");

        // ------------------------------------------------------------
        // Capture System.out because StatusPrinter writes directly to it.
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, "UTF-8"));

        try {
            // --------------------------------------------------------
            // 1) Threshold earlier than the error → output must contain it.
            // --------------------------------------------------------
            long earlyThreshold = System.currentTimeMillis() - 1_000L; // 1 second ago
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, earlyThreshold);
            String out1 = captured.toString("UTF-8");
            assertThat("Output should contain the error message", out1,
                    Matchers.containsString("test error"));

            // --------------------------------------------------------
            // 2) Threshold later than the error → nothing should be printed.
            // --------------------------------------------------------
            captured.reset();
            long lateThreshold = System.currentTimeMillis() + 1_000L; // 1 second in the future
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, lateThreshold);
            String out2 = captured.toString("UTF-8");
            assertTrue("No output expected when threshold is after the error timestamp", out2.isEmpty());

        } finally {
            // Restore the original System.out to avoid side‑effects for other tests.
            System.setOut(originalOut);
        }
    }
}
