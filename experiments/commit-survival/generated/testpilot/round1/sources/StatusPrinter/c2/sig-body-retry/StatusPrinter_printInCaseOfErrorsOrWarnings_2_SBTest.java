package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- arrange -------------------------------------------------------
        // Create a mock StatusManager that returns a list containing an error status.
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        ErrorStatus error = new ErrorStatus("test error message", null);
        Mockito.when(statusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(error));

        // Mock a Context that returns the above StatusManager.
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Capture System.out output.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        } finally {
            // ----- cleanup -----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = capturedOut.toString();
        // The printer should have printed the error message we added.
        assertThat(output, containsString("test error message"));
        // It should also contain the word "ERROR" (the level of the status).
        assertThat(output, containsString("ERROR"));
    }
}
