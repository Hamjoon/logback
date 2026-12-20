package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printIfErrorsOccured_4_STest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Save original System.out
        PrintStream originalOut = System.out;

        try {
            // -------------------------------------------------
            // Scenario 1: context contains an error status -> output should contain the error message
            // -------------------------------------------------
            // Build a real StatusManager with an ErrorStatus
            BasicStatusManager errorManager = new BasicStatusManager();
            errorManager.add(new ErrorStatus("test error message", this));

            // Mock a Context that returns the above manager
            Context errorContext = Mockito.mock(Context.class);
            Mockito.when(errorContext.getStatusManager()).thenReturn(errorManager);

            // Capture System.out
            ByteArrayOutputStream outWithError = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outWithError));

            // Invoke the method under test
            StatusPrinter.printIfErrorsOccured(errorContext);

            // Verify that the printed output contains the error message
            String printedWithError = outWithError.toString();
            assertThat("Output should contain the error message when errors are present",
                    printedWithError, containsString("test error message"));

            // -------------------------------------------------
            // Scenario 2: context contains no error status -> output should be empty
            // -------------------------------------------------
            BasicStatusManager cleanManager = new BasicStatusManager(); // no statuses added
            Context cleanContext = Mockito.mock(Context.class);
            Mockito.when(cleanContext.getStatusManager()).thenReturn(cleanManager);

            // Capture System.out again
            ByteArrayOutputStream outWithoutError = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outWithoutError));

            // Invoke the method under test
            StatusPrinter.printIfErrorsOccured(cleanContext);

            // Verify that nothing was printed
            String printedWithoutError = outWithoutError.toString();
            assertThat("Output should be empty when no errors are present",
                    printedWithoutError, isEmptyString());

        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
