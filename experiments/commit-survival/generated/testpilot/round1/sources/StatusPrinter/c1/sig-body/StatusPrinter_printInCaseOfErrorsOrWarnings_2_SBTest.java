package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            // ---------- scenario 1: context contains an error status ----------
            Context errorContext = Mockito.mock(Context.class);
            StatusManager errorSm = Mockito.mock(StatusManager.class);
            Mockito.when(errorContext.getStatusManager()).thenReturn(errorSm);

            List<Status> errorList = new ArrayList<>();
            errorList.add(new ErrorStatus("test error message", errorContext));
            Mockito.when(errorSm.getCopyOfStatusList()).thenReturn(errorList);

            // invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(errorContext);

            String outputWithError = outContent.toString();
            // verify that the error message was printed
            assertThat("Output should contain the error message", outputWithError,
                    containsString("test error message"));
            // clean the buffer for the next scenario
            outContent.reset();

            // ---------- scenario 2: context contains no error/warning ----------
            Context okContext = Mockito.mock(Context.class);
            StatusManager okSm = Mockito.mock(StatusManager.class);
            Mockito.when(okContext.getStatusManager()).thenReturn(okSm);
            Mockito.when(okSm.getCopyOfStatusList()).thenReturn(new ArrayList<>());

            // invoke the method again
            StatusPrinter.printInCaseOfErrorsOrWarnings(okContext);

            String outputWithoutError = outContent.toString();
            // verify that nothing was printed
            assertThat("Output should be empty when there are no errors or warnings",
                    outputWithoutError, isEmptyString());

        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
