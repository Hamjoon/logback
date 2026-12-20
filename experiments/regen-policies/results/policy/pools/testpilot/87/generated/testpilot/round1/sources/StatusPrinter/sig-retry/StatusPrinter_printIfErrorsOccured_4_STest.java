package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_STest {

    @Test
    public void testPrintIfErrorsOccured() {
        // ---------- set up a context that contains an ERROR status ----------
        Context errorContext = Mockito.mock(Context.class);
        StatusManager errorSM = Mockito.mock(StatusManager.class);
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        // make the status manager return a list with the error status
        List<Status> errorList = Collections.singletonList(errorStatus);
        Mockito.when(errorSM.getCopyOfStatusList()).thenReturn(errorList);
        Mockito.when(errorContext.getStatusManager()).thenReturn(errorSM);

        // ---------- set up a context that contains only INFO status ----------
        Context infoContext = Mockito.mock(Context.class);
        StatusManager infoSM = Mockito.mock(StatusManager.class);
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        List<Status> infoList = Collections.singletonList(infoStatus);
        Mockito.when(infoSM.getCopyOfStatusList()).thenReturn(infoList);
        Mockito.when(infoContext.getStatusManager()).thenReturn(infoSM);

        // ---------- capture System.err (StatusPrinter writes to err) ----------
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setErr(new PrintStream(baos));

        try {
            // invoke with error context – should produce output
            StatusPrinter.printIfErrorsOccured(errorContext);
            String outWithError = baos.toString();
            assertFalse("Output should not be empty when an error status is present", outWithError.isEmpty());
            assertTrue("Output should contain the word 'ERROR' when an error status is present",
                    outWithError.toUpperCase().contains("ERROR"));

            // reset the buffer for the next call
            baos.reset();

            // invoke with info‑only context – should produce no output
            StatusPrinter.printIfErrorsOccured(infoContext);
            String outWithoutError = baos.toString();
            assertTrue("Output should be empty when no error status is present", outWithoutError.isEmpty());
        } finally {
            // restore original System.err even if the test fails
            System.setErr(originalErr);
        }
    }
}
