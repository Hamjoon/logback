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

public class StatusPrinter_print_8_SBTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock two Status objects: one below the threshold, one at/above it
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getMessage()).thenReturn("info message");
        Mockito.when(infoStatus.getOrigin()).thenReturn((Context) null);
        Mockito.when(infoStatus.getThrowable()).thenReturn(null);

        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getMessage()).thenReturn("warn message");
        Mockito.when(warnStatus.getOrigin()).thenReturn((Context) null);
        Mockito.when(warnStatus.getThrowable()).thenReturn(null);

        // mock the StatusManager to return the two statuses
        StatusManager sm = Mockito.mock(StatusManager.class);
        List<Status> statusList = Arrays.asList(infoStatus, warnStatus);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.err (StatusPrinter writes to System.err)
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setErr(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // threshold = WARN, so only the WARN status should be printed
            StatusPrinter.print(sm, Status.WARN);

            // ----- assert ------------------------------------------------------
            String output = baos.toString();

            // The WARN message must appear
            assertTrue("WARN message should be printed", output.contains("warn message"));
            // The INFO message must NOT appear because its level is below the threshold
            assertFalse("INFO message should NOT be printed", output.contains("info message"));
        } finally {
            // restore original System.err even if the test fails
            System.setErr(originalErr);
        }
    }
}
