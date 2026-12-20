package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ------------------------------------------------------------
        // 1. Set‑up a mock Context with a StatusManager that contains an
        //    ErrorStatus whose timestamp is after the supplied threshold.
        // ------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        long errorTimestamp = System.currentTimeMillis();
        long threshold = errorTimestamp - 1000; // threshold is earlier than the error

        // ErrorStatus records the current time in its constructor, which is
        // already after the threshold, so we do not need to set it manually.
        ErrorStatus errorStatus = new ErrorStatus("TEST‑ERROR‑MESSAGE", null);

        List<Status> statusListWithError = Collections.<Status>singletonList(errorStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusListWithError);

        // ------------------------------------------------------------
        // 2. Capture System.out so we can inspect what StatusPrinter prints.
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ------------------------------------------------------------
            // 3. Invoke the method under test – it should detect the error
            //    and delegate to StatusPrinter.print, which writes to System.out.
            // ------------------------------------------------------------
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, threshold);

            // ------------------------------------------------------------
            // 4. Verify that the printed output contains the error message.
            // ------------------------------------------------------------
            String printed = baos.toString("UTF-8");
            assertThat("Output should contain the error message", printed,
                    containsString("TEST‑ERROR‑MESSAGE"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // ------------------------------------------------------------
        // 5. Now test the negative case: no error/warning after the threshold.
        //    The printer must remain silent.
        // ------------------------------------------------------------
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, threshold);
            String printed = baos.toString("UTF-8");
            assertThat("Output should be empty when there are no errors/warnings",
                    printed, isEmptyString());
        } finally {
            System.setOut(originalOut);
        }
    }
}
