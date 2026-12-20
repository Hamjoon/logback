package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- arrange -------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        long now = System.currentTimeMillis();
        long threshold = now - 1_000L; // 1 second before “now”

        // status that should be printed (WARN after threshold)
        WarnStatus warnAfter = new WarnStatus("Warn after threshold", this);
        warnAfter.setDate(now); // <-- use setDate instead of the non‑existent setTimestamp

        // status that should NOT be printed (INFO after threshold)
        InfoStatus infoAfter = new InfoStatus("Info after threshold", this);
        infoAfter.setDate(now);

        // status that should NOT be printed (ERROR before threshold)
        ErrorStatus errorBefore = new ErrorStatus("Error before threshold", this);
        errorBefore.setDate(threshold - 5_000L);

        List<Status> statusList = new ArrayList<>();
        statusList.add(infoAfter);
        statusList.add(warnAfter);
        statusList.add(errorBefore);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        String output = baos.toString();

        // ----- assert --------------------------------------------------------
        // WARN level after the threshold must be printed
        assertThat(output, Matchers.containsString("WARN"));
        assertThat(output, Matchers.containsString("Warn after threshold"));

        // INFO level must never be printed
        assertThat(output, Matchers.not(Matchers.containsString("INFO")));
        assertThat(output, Matchers.not(Matchers.containsString("Info after threshold")));

        // ERROR before the threshold must not be printed
        assertThat(output, Matchers.not(Matchers.containsString("Error before threshold")));
    }
}
