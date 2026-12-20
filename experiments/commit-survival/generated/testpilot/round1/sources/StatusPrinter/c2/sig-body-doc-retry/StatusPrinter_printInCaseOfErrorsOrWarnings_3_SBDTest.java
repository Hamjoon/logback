package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ------------------------------------------------------------
        // 1. Prepare a Context whose StatusManager contains a WARN status
        // ------------------------------------------------------------
        WarnStatus warnStatus = new WarnStatus("test warning message", null);

        // Mock a StatusManager that returns the warning we just created
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(statusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(warnStatus));

        // Mock the Context to return the mocked StatusManager
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(context.getName()).thenReturn("testContext");

        // ------------------------------------------------------------
        // 2. Capture System.out
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // ------------------------------------------------------------
            // 3. Invoke the method with a low threshold – the warning should be printed
            // ------------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
            String outputLowThreshold = captured.toString();

            assertTrue("Output should contain the warning message",
                    outputLowThreshold.contains("test warning message"));
            assertTrue("Output should contain the word WARN",
                    outputLowThreshold.toUpperCase().contains("WARN"));

            // ------------------------------------------------------------
            // 4. Reset the capture buffer and invoke with a high threshold – nothing should be printed
            // ------------------------------------------------------------
            captured.reset();
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, Long.MAX_VALUE);
            String outputHighThreshold = captured.toString();

            assertEquals("No output expected when threshold excludes the warning", "", outputHighThreshold);
        } finally {
            // ------------------------------------------------------------
            // 5. Restore original System.out
            // ------------------------------------------------------------
            System.setOut(originalOut);
        }
    }
}
