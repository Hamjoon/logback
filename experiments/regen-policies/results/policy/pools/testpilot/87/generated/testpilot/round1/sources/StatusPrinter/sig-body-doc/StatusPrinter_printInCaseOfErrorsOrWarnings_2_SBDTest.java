package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -------------------------------------------------
            // Scenario 1: only INFO status – nothing should be printed
            // -------------------------------------------------
            Context ctxInfo = Mockito.mock(Context.class);
            StatusManager smInfo = Mockito.mock(StatusManager.class);
            Mockito.when(ctxInfo.getStatusManager()).thenReturn(smInfo);

            Status info = Mockito.mock(Status.class);
            Mockito.when(info.getLevel()).thenReturn(Status.INFO);
            Mockito.when(info.getMessage()).thenReturn("just an info");

            List<Status> infoList = Collections.singletonList(info);
            Mockito.when(smInfo.getCopyOfStatusList()).thenReturn(infoList);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxInfo);
            assertEquals("No output expected for INFO‑only statuses",
                    "", baos.toString().trim());

            // Reset the captured output for the next scenario
            baos.reset();

            // -------------------------------------------------
            // Scenario 2: WARN and ERROR statuses – they should be printed
            // -------------------------------------------------
            Context ctxWarn = Mockito.mock(Context.class);
            StatusManager smWarn = Mockito.mock(StatusManager.class);
            Mockito.when(ctxWarn.getStatusManager()).thenReturn(smWarn);

            Status warn = Mockito.mock(Status.class);
            Mockito.when(warn.getLevel()).thenReturn(Status.WARN);
            Mockito.when(warn.getMessage()).thenReturn("a warning occurred");

            Status error = Mockito.mock(Status.class);
            Mockito.when(error.getLevel()).thenReturn(Status.ERROR);
            Mockito.when(error.getMessage()).thenReturn("an error occurred");

            List<Status> warnErrorList = Arrays.asList(warn, error);
            Mockito.when(smWarn.getCopyOfStatusList()).thenReturn(warnErrorList);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWarn);
            String output = baos.toString();

            // Verify that WARN and ERROR levels and their messages appear in the output
            assertThat(output, Matchers.containsString("WARN"));
            assertThat(output, Matchers.containsString("a warning occurred"));
            assertThat(output, Matchers.containsString("ERROR"));
            assertThat(output, Matchers.containsString("an error occurred"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
