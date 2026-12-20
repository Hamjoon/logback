package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create a warning and an error status
        WarnStatus warn = new WarnStatus("warn message", null);
        ErrorStatus error = new ErrorStatus("error message", null);
        List<Status> statusList = Arrays.asList(warn, error);

        // The StatusManager will return the list we created
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act -------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
            String output = baos.toString();

            // ----- assert ----------------------------------------------------
            // The output should contain both the warning and the error
            assertThat(output, containsString("WARN"));
            assertThat(output, containsString("warn message"));
            assertThat(output, containsString("ERROR"));
            assertThat(output, containsString("error message"));

            // ----- act (no statuses) -----------------------------------------
            // Now make the manager return an empty list and verify nothing is printed
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
            baos.reset();
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
            String emptyOutput = baos.toString();

            // ----- assert (no output) ----------------------------------------
            assertEquals("", emptyOutput.trim());
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
