package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Preserve original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -------------------------------------------------
            // 1. Context with a WARN status → should be printed
            // -------------------------------------------------
            Context ctxWarn = Mockito.mock(Context.class);
            StatusManager smWarn = Mockito.mock(StatusManager.class);
            Mockito.when(ctxWarn.getStatusManager()).thenReturn(smWarn);

            WarnStatus warnStatus = new WarnStatus("test warning", new Object());
            Mockito.when(smWarn.getCopyOfStatusList()).thenReturn(Collections.singletonList(warnStatus));

            // invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWarn, Status.WARN);

            String outputWarn = baos.toString();
            assertThat("Output should contain the warning message", outputWarn, containsString("test warning"));
            assertThat("Output should contain the word WARN", outputWarn, containsString("WARN"));

            // -------------------------------------------------
            // 2. Context with only INFO status → nothing printed
            // -------------------------------------------------
            baos.reset(); // clear previous output

            Context ctxInfo = Mockito.mock(Context.class);
            StatusManager smInfo = Mockito.mock(StatusManager.class);
            Mockito.when(ctxInfo.getStatusManager()).thenReturn(smInfo);

            InfoStatus infoStatus = new InfoStatus("just info", new Object());
            Mockito.when(smInfo.getCopyOfStatusList()).thenReturn(Collections.singletonList(infoStatus));

            // invoke again
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxInfo, Status.WARN);

            String outputInfo = baos.toString();
            assertTrue("No output should be produced for INFO‑only statuses", outputInfo.trim().isEmpty());

        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
