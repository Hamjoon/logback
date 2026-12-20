package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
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
        // Save original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ---------- Scenario 1: no error statuses ----------
            Context ctxNoError = Mockito.mock(Context.class);
            StatusManager smNoError = Mockito.mock(StatusManager.class);
            Mockito.when(ctxNoError.getStatusManager()).thenReturn(smNoError);
            Mockito.when(smNoError.getCopyOfStatusList()).thenReturn(Collections.emptyList());

            StatusPrinter.printIfErrorsOccured(ctxNoError);
            assertEquals("When there are no error statuses nothing should be printed",
                    "", baos.toString().trim());

            // ---------- Scenario 2: at least one error status ----------
            baos.reset(); // clear previous output

            Context ctxWithError = Mockito.mock(Context.class);
            StatusManager smWithError = Mockito.mock(StatusManager.class);
            Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

            Status errorStatus = new ErrorStatus("test error message", null);
            List<Status> errorList = Collections.singletonList(errorStatus);
            Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(errorList);

            StatusPrinter.printIfErrorsOccured(ctxWithError);
            String output = baos.toString();

            // The printed output should contain the error message we supplied
            assertTrue("Output should contain the error message when an error status is present",
                    output.contains("test error message"));
        } finally {
            // Restore original System.out no matter what happens
            System.setOut(originalOut);
        }
    }
}
