package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock Context and StatusManager
        // --------------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // --------------------------------------------------------------------
        // Arrange – first scenario: warnings/errors after the threshold
        // --------------------------------------------------------------------
        Status info = new InfoStatus("info message", "origin");
        Status warn = new WarnStatus("warn message", "origin");
        Status error = new ErrorStatus("error message", "origin");

        // set explicit timestamps (ms) via reflection
        setDate(info, 500L);   // before threshold
        setDate(warn, 1500L);  // after threshold
        setDate(error, 2000L); // after threshold

        List<Status> mixedList = Arrays.asList(info, warn, error);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(mixedList);

        long threshold = 1000L;

        // Capture System.out
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outCapture));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);
        } finally {
            System.setOut(originalOut);
        }

        String output = outCapture.toString("UTF-8");

        // --------------------------------------------------------------------
        // Assert – only WARN and ERROR messages are printed
        // --------------------------------------------------------------------
        assertThat(output, containsString("warn message"));
        assertThat(output, containsString("error message"));
        assertThat(output, not(containsString("info message")));

        // --------------------------------------------------------------------
        // Arrange – second scenario: no warnings/errors after the threshold
        // --------------------------------------------------------------------
        Status oldWarn = new WarnStatus("old warn", "origin");
        setDate(oldWarn, 800L); // before threshold

        List<Status> oldList = Collections.singletonList(oldWarn);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(oldList);

        outCapture.reset();
        System.setOut(new PrintStream(outCapture));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);
        } finally {
            System.setOut(originalOut);
        }

        String output2 = outCapture.toString("UTF-8");

        // --------------------------------------------------------------------
        // Assert – nothing (or at least not the warning) is printed
        // --------------------------------------------------------------------
        assertThat(output2, not(containsString("old warn")));
    }

    /**
     * Helper that forces a {@link Status} to have the supplied timestamp.
     */
    private static void setDate(Status status, long timestamp) throws Exception {
        Field dateField = Status.class.getDeclaredField("date");
        dateField.setAccessible(true);
        dateField.setLong(status, timestamp);
    }
}
