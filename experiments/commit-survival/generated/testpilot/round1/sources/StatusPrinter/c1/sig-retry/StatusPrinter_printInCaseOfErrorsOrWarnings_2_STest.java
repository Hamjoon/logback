package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));

        try {
            // -----------------------------------------------------------------
            // 1. No errors or warnings – nothing should be printed
            // -----------------------------------------------------------------
            Context emptyContext = Mockito.mock(Context.class);
            StatusManager emptyManager = new SimpleStatusManager(); // concrete implementation
            Mockito.when(emptyContext.getStatusManager()).thenReturn(emptyManager);

            StatusPrinter.printInCaseOfErrorsOrWarnings(emptyContext);
            assertThat("No output expected when there are no errors/warnings",
                    outCapture.toString(), isEmptyString());

            // -----------------------------------------------------------------
            // 2. Add an error status – the printer should output it
            // -----------------------------------------------------------------
            outCapture.reset(); // clear previous capture

            Context errorContext = Mockito.mock(Context.class);
            StatusManager errorManager = new SimpleStatusManager(); // concrete implementation
            // create an error status with a distinct message
            ErrorStatus errorStatus = new ErrorStatus("TEST_ERROR_MESSAGE", null);
            errorManager.add(errorStatus);
            Mockito.when(errorContext.getStatusManager()).thenReturn(errorManager);

            StatusPrinter.printInCaseOfErrorsOrWarnings(errorContext);
            String output = outCapture.toString();

            // The output should contain the error level and the message we set
            assertThat("Output should contain the error level indicator",
                    output, containsString("ERROR"));
            assertThat("Output should contain the custom error message",
                    output, containsString("TEST_ERROR_MESSAGE"));
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
