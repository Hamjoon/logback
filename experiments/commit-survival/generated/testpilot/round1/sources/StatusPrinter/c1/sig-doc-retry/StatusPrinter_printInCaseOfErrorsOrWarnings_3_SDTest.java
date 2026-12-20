package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // -----------------------------------------------------------------
        // 1. Verify that nothing is printed when there are no warning/error
        //    statuses in the context.
        // -----------------------------------------------------------------
        Context emptyContext = Mockito.mock(Context.class);
        StatusManager emptyManager = Mockito.mock(StatusManager.class);
        Mockito.when(emptyContext.getStatusManager()).thenReturn(emptyManager);
        Mockito.when(emptyManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        PrintStream originalOut = System.out;
        ByteArrayOutputStream baosEmpty = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baosEmpty));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(emptyContext, 0L);
        } finally {
            System.setOut(originalOut);
        }

        String outputEmpty = baosEmpty.toString();
        assertThat("No output expected when there are no statuses", outputEmpty, isEmptyString());

        // -----------------------------------------------------------------
        // 2. Verify that an error status occurring after the threshold is printed.
        // -----------------------------------------------------------------
        Context errorContext = Mockito.mock(Context.class);
        StatusManager errorManager = Mockito.mock(StatusManager.class);
        Mockito.when(errorContext.getStatusManager()).thenReturn(errorManager);

        // create an error status; its timestamp is set internally to the current time
        ErrorStatus errorStatus = new ErrorStatus("test error message", new Object());

        // capture the timestamp that the status recorded (it is set at construction time)
        long statusTimestamp = System.currentTimeMillis();

        // use a threshold that is just before the status timestamp
        long threshold = statusTimestamp - 10L;

        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(errorManager.getCopyOfStatusList()).thenReturn(statusList);

        ByteArrayOutputStream baosError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baosError));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(errorContext, threshold);
        } finally {
            System.setOut(originalOut);
        }

        String outputError = baosError.toString();
        assertThat("Output should contain the error message", outputError, containsString("test error message"));
        // also ensure that the printed line contains the timestamp (optional sanity check)
        assertThat("Output should contain the timestamp of the status", outputError, containsString(Long.toString(statusTimestamp)));
    }
}
