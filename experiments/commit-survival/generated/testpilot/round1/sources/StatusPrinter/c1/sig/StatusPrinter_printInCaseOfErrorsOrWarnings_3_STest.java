package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- set up a mock Context that returns a real StatusManager -----
        Context mockContext = Mockito.mock(Context.class);
        StatusManager statusManager = new StatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // ----- create a warning (error) status that is recent -----
        long now = System.currentTimeMillis();
        Status errorStatus = new ErrorStatus("recent error", null);
        // force the timestamp to be "now" (the constructor already does this, but we set it explicitly for clarity)
        // The Status class does not expose a setter, so we rely on the constructor timestamp.
        statusManager.add(errorStatus);

        // ----- capture System.out -----
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            // ----- invoke the method with a generous threshold (1 second) -----
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 1000L);
        } finally {
            // restore original System.out
            System.setOut(originalOut);
        }

        String outputWithError = outContent.toString();
        // The printer should have emitted something that contains our error message
        assertThat("Output should contain the recent error message", outputWithError, containsString("recent error"));

        // ----- now test the case where there are only INFO statuses (no warnings/errors) -----
        // reset the status manager to contain only an INFO status
        StatusManager infoOnlyManager = new StatusManager();
        infoOnlyManager.add(new InfoStatus("just info", null));
        Mockito.when(mockContext.getStatusManager()).thenReturn(infoOnlyManager);

        // capture output again
        outContent.reset();
        System.setOut(new PrintStream(outContent));
        try {
            // use the same threshold; there are no warnings/errors, so nothing should be printed
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 1000L);
        } finally {
            System.setOut(originalOut);
        }

        String outputWithInfoOnly = outContent.toString();
        // The printer should produce no output when there are no warnings/errors
        assertThat("Output should be empty when there are no warnings or errors", outputWithInfoOnly, isEmptyString());
    }
}
