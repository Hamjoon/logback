package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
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

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        PrintStream originalOut = System.out;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos));

            // -------------------------------------------------
            // Scenario 1: only INFO status → nothing should be printed
            // -------------------------------------------------
            Context ctxInfo = Mockito.mock(Context.class);
            StatusManager smInfo = Mockito.mock(StatusManager.class);
            Mockito.when(ctxInfo.getStatusManager()).thenReturn(smInfo);
            List<Status> infoList = Collections.singletonList(new Status(Status.INFO, "info message"));
            Mockito.when(smInfo.getCopyOfStatusList()).thenReturn(infoList);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxInfo);
            String outInfo = baos.toString();
            assertTrue("Expected no output when only INFO statuses are present", outInfo.trim().isEmpty());

            // -------------------------------------------------
            // Scenario 2: a WARN status is present → output should contain it
            // -------------------------------------------------
            baos.reset();
            Context ctxWarn = Mockito.mock(Context.class);
            StatusManager smWarn = Mockito.mock(StatusManager.class);
            Mockito.when(ctxWarn.getStatusManager()).thenReturn(smWarn);
            List<Status> warnList = Collections.singletonList(new Status(Status.WARN, "warn message"));
            Mockito.when(smWarn.getCopyOfStatusList()).thenReturn(warnList);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWarn);
            String outWarn = baos.toString();

            // The printed line includes the level name (WARN) and the message we supplied
            assertThat(outWarn, Matchers.containsString("WARN"));
            assertThat(outWarn, Matchers.containsString("warn message"));
        } finally {
            System.setOut(originalOut);
        }
    }
}
