package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusImpl;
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

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Save original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // Scenario 1 – there are WARN and ERROR statuses, they must be printed
            // -----------------------------------------------------------------
            Context ctx = Mockito.mock(Context.class);
            StatusManager sm = Mockito.mock(StatusManager.class);
            Mockito.when(ctx.getStatusManager()).thenReturn(sm);

            List<Status> mixed = new ArrayList<>();

            Status info = new StatusImpl(ctx, "info message", null);
            info.setLevel(Status.INFO);
            mixed.add(info);

            Status warn = new StatusImpl(ctx, "warn message", null);
            warn.setLevel(Status.WARN);
            mixed.add(warn);

            Status error = new StatusImpl(ctx, "error message", null);
            error.setLevel(Status.ERROR);
            mixed.add(error);

            Mockito.when(sm.getCopyOfStatusList()).thenReturn(mixed);

            // invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);

            String output = baos.toString();

            // INFO should NOT appear, WARN and ERROR should
            assertThat(output, not(containsString("info message")));
            assertThat(output, containsString("WARN"));
            assertThat(output, containsString("warn message"));
            assertThat(output, containsString("ERROR"));
            assertThat(output, containsString("error message"));

            // -----------------------------------------------------------------
            // Scenario 2 – only INFO statuses, nothing should be printed
            // -----------------------------------------------------------------
            baos.reset();

            List<Status> onlyInfo = new ArrayList<>();
            Status infoOnly = new StatusImpl(ctx, "only info", null);
            infoOnly.setLevel(Status.INFO);
            onlyInfo.add(infoOnly);
            Mockito.when(sm.getCopyOfStatusList()).thenReturn(onlyInfo);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
            String output2 = baos.toString();

            // The printer should emit nothing (or only whitespace)
            assertTrue("Expected no output for pure INFO statuses", output2.trim().isEmpty());

        } finally {
            // Restore original System.out no matter what happens
            System.setOut(originalOut);
        }
    }
}
