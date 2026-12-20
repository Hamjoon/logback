package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusPrinter_printIfErrorsOccured_4_SDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // 1. No error case – nothing should be printed
            // -----------------------------------------------------------------
            Context ctxNoError = Mockito.mock(Context.class);
            StatusManager smNoError = Mockito.mock(StatusManager.class);
            Mockito.when(ctxNoError.getStatusManager()).thenReturn(smNoError);
            // simulate a status manager with no errors
            Mockito.when(smNoError.getLevel()).thenReturn(Status.INFO);
            Mockito.when(smNoError.getCopyOfStatusList()).thenReturn(Collections.emptyList());

            StatusPrinter.printIfErrorsOccured(ctxNoError);
            String outputNoError = baos.toString();
            assertTrue("Expected no output when there are no error statuses", outputNoError.trim().isEmpty());

            // -----------------------------------------------------------------
            // 2. Error case – the error message should be printed
            // -----------------------------------------------------------------
            baos.reset(); // clear previous output

            Context ctxError = Mockito.mock(Context.class);
            StatusManager smError = Mockito.mock(StatusManager.class);
            Mockito.when(ctxError.getStatusManager()).thenReturn(smError);
            // simulate a status manager that has an error
            Mockito.when(smError.getLevel()).thenReturn(Status.ERROR);
            ErrorStatus errorStatus = new ErrorStatus("test error message", null);
            List<ErrorStatus> errorList = Collections.singletonList(errorStatus);
            Mockito.when(smError.getCopyOfStatusList()).thenReturn(errorList);

            StatusPrinter.printIfErrorsOccured(ctxError);
            String outputError = baos.toString();

            // The printed output should contain the error message we added
            assertThat(outputError, Matchers.containsString("test error message"));
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
