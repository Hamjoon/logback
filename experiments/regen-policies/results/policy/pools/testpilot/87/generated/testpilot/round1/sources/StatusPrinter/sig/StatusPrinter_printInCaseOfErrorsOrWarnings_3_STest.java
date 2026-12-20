package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // Scenario 1 – there is an error (or warning) and an info status.
            // The error should be printed, the info should not.
            // -----------------------------------------------------------------
            Context ctxWithError = Mockito.mock(Context.class);
            StatusManager smWithError = Mockito.mock(StatusManager.class);
            Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

            ErrorStatus error = new ErrorStatus("error message", null);
            InfoStatus info = new InfoStatus("info message", null);
            // make sure timestamps are after the threshold (0)
            long now = System.currentTimeMillis();
            error.setDate(now);
            info.setDate(now);

            List<Status> mixedList = Arrays.asList(error, info);
            Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(mixedList);

            // invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWithError, 0L);

            String output1 = baos.toString();
            // the error message must appear, the info message must not
            assertThat(output1, containsString("error message"));
            assertThat(output1, not(containsString("info message")));

            // -----------------------------------------------------------------
            // Scenario 2 – only info statuses (no errors/warnings).
            // Nothing should be printed.
            // -----------------------------------------------------------------
            baos.reset(); // clear previous output

            Context ctxOnlyInfo = Mockito.mock(Context.class);
            StatusManager smOnlyInfo = Mockito.mock(StatusManager.class);
            Mockito.when(ctxOnlyInfo.getStatusManager()).thenReturn(smOnlyInfo);

            InfoStatus onlyInfo = new InfoStatus("sole info", null);
            onlyInfo.setDate(now);
            List<Status> infoOnlyList = Collections.singletonList(onlyInfo);
            Mockito.when(smOnlyInfo.getCopyOfStatusList()).thenReturn(infoOnlyList);

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxOnlyInfo, 0L);

            String output2 = baos.toString();
            // No output expected for a list without errors or warnings
            assertThat(output2, isEmptyString());

        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }
    }
}
