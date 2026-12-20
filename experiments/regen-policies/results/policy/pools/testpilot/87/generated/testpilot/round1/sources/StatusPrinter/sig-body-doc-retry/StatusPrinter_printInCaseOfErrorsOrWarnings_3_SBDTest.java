package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- arrange -------------------------------------------------------
        // timestamps (ms) – choose arbitrary values
        long base = System.currentTimeMillis();
        long threshold = base + 1000; // anything after this should be printed

        // status before threshold – should NOT be printed
        Status infoBefore = Mockito.mock(Status.class);
        Mockito.when(infoBefore.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoBefore.getMessage()).thenReturn("info before");
        Mockito.when(infoBefore.getTimeStamp()).thenReturn(base - 500);

        Status warnBefore = Mockito.mock(Status.class);
        Mockito.when(warnBefore.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnBefore.getMessage()).thenReturn("warn before");
        Mockito.when(warnBefore.getTimeStamp()).thenReturn(base - 200);

        // status after threshold – should be printed (WARN and ERROR)
        Status errorAfter = Mockito.mock(Status.class);
        Mockito.when(errorAfter.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorAfter.getMessage()).thenReturn("error after");
        Mockito.when(errorAfter.getTimeStamp()).thenReturn(threshold + 10);

        Status warnAfter = Mockito.mock(Status.class);
        Mockito.when(warnAfter.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnAfter.getMessage()).thenReturn("warn after");
        Mockito.when(warnAfter.getTimeStamp()).thenReturn(threshold + 20);

        List<Status> allStatuses = Arrays.asList(infoBefore, warnBefore, errorAfter, warnAfter);

        // mock StatusManager to return our list
        StatusManager mockMgr = Mockito.mock(StatusManager.class);
        Mockito.when(mockMgr.getCopyOfStatusList()).thenReturn(allStatuses);

        // mock Context to return the mocked manager
        Context mockCtx = Mockito.mock(Context.class);
        Mockito.when(mockCtx.getStatusManager()).thenReturn(mockMgr);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockCtx, threshold);
        } finally {
            // ----- cleanup -----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // messages that should appear
        assertTrue("Output should contain error message", output.contains("error after"));
        assertTrue("Output should contain warn message", output.contains("warn after"));

        // messages that must NOT appear
        assertFalse("Output must not contain info before", output.contains("info before"));
        assertFalse("Output must not contain warn before", output.contains("warn before"));
    }
}
