package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_SBTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // ----- set up mocks -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- capture System.out --------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            // ----- scenario 1: no error status --------------------------------
            // In current Logback API the highest level is obtained via getLevel()
            Mockito.when(statusManager.getLevel()).thenReturn(Status.WARN);
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());

            StatusPrinter.printIfErrorsOccured(context);
            String outputNoError = outContent.toString();
            assertThat("No output should be produced when there are no error statuses",
                    outputNoError, isEmptyString());

            // ----- reset the captured output -----------------------------------
            outContent.reset();

            // ----- scenario 2: an error status is present --------------------
            // Use the concrete ErrorStatus class (Status is abstract in recent versions)
            ErrorStatus errorStatus = new ErrorStatus("test error message", null);
            Mockito.when(statusManager.getLevel()).thenReturn(Status.ERROR);
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(errorStatus));

            StatusPrinter.printIfErrorsOccured(context);
            String outputWithError = outContent.toString();

            // The printed output should contain the error message and the level
            assertThat(outputWithError, containsString("ERROR"));
            assertThat(outputWithError, containsString("test error message"));
        } finally {
            // ----- restore original System.out ---------------------------------
            System.setOut(originalOut);
        }
    }
}
