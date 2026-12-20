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

public class StatusPrinter_print_6_SBTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock three Status objects with different levels
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getMessage()).thenReturn("info message");

        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getMessage()).thenReturn("warn message");

        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getMessage()).thenReturn("error message");

        // mock StatusManager to return the list of statuses
        List<Status> statusList = Arrays.asList(infoStatus, warnStatus, errorStatus);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // mock Context to return the mocked StatusManager
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // capture System.err (StatusPrinter writes to System.err)
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setErr(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // threshold set to WARN – only WARN and ERROR should be printed
            StatusPrinter.print(context, Status.WARN);
        } finally {
            // restore original System.err
            System.setErr(originalErr);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // messages with level >= WARN must appear
        assertTrue("WARN message should be printed", output.contains("warn message"));
        assertTrue("ERROR message should be printed", output.contains("error message"));

        // messages below the threshold must NOT appear
        assertFalse("INFO message should NOT be printed", output.contains("info message"));
    }
}
