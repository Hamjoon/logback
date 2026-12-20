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
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // --- set up a context that contains a WARN status (should be printed) ---
        Context warnContext = Mockito.mock(Context.class);
        StatusManager warnSm = Mockito.mock(StatusManager.class);
        Status warnStatus = new WarnStatus("warning message", null);
        List<Status> warnList = Collections.singletonList(warnStatus);
        Mockito.when(warnContext.getStatusManager()).thenReturn(warnSm);
        Mockito.when(warnSm.getCopyOfStatusList()).thenReturn(warnList);

        // --- set up a context that contains only INFO status (should NOT be printed) ---
        Context infoContext = Mockito.mock(Context.class);
        StatusManager infoSm = Mockito.mock(StatusManager.class);
        Status infoStatus = new InfoStatus("info message", null);
        List<Status> infoList = Collections.singletonList(infoStatus);
        Mockito.when(infoContext.getStatusManager()).thenReturn(infoSm);
        Mockito.when(infoSm.getCopyOfStatusList()).thenReturn(infoList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // invoke with WARN context – should produce output
            StatusPrinter.printInCaseOfErrorsOrWarnings(warnContext);
            String warnOutput = baos.toString();
            assertTrue("Output should contain the warning message", warnOutput.contains("warning message"));
            assertTrue("Output should contain the level WARN", warnOutput.contains("WARN"));

            // reset the buffer for the next call
            baos.reset();

            // invoke with INFO‑only context – should produce no output
            StatusPrinter.printInCaseOfErrorsOrWarnings(infoContext);
            String infoOutput = baos.toString();
            assertTrue("No output expected when only INFO statuses are present", infoOutput.isEmpty());
        } finally {
            // restore original System.out
            System.setOut(originalOut);
        }
    }
}
