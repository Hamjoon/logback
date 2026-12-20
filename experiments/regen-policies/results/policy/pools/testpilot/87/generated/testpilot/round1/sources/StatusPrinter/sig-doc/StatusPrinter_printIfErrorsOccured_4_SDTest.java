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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_SDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // ----- arrange -------------------------------------------------------
        // a status with level ERROR
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getMessage()).thenReturn("error occurred");

        // a status with level INFO (no error)
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getMessage()).thenReturn("info message");

        // mock StatusManager to return two different lists on successive calls
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        List<Status> listWithError = Arrays.asList(infoStatus, errorStatus);
        List<Status> listWithoutError = Arrays.asList(infoStatus);
        Mockito.when(statusManager.getCopyOfStatusList())
               .thenReturn(listWithError)      // first call
               .thenReturn(listWithoutError); // second call

        // mock Context to return the mocked StatusManager
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // capture System.out (StatusPrinter prints to System.out)
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act & assert (error present) --------------------------------
            StatusPrinter.printIfErrorsOccured(context);
            String outputWithError = baos.toString();
            assertThat("Output should contain the error message when an error status exists",
                       outputWithError, containsString("error occurred"));

            // reset the captured output for the next invocation
            baos.reset();

            // ----- act & assert (no error) ------------------------------------
            StatusPrinter.printIfErrorsOccured(context);
            String outputWithoutError = baos.toString();
            assertThat("Output should be empty when no error status exists",
                       outputWithoutError, isEmptyString());
        } finally {
            // restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
