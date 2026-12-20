package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(StatusManager, long)}.
 */
public class StatusPrinter_print_8_STest {

    @Test
    public void testPrint() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ------------------------------------------------------------
            // Prepare a mock StatusManager with two statuses:
            //   - an ErrorStatus (level = ERROR)
            //   - an InfoStatus  (level = INFO)
            // ------------------------------------------------------------
            StatusManager sm = Mockito.mock(StatusManager.class);
            List<Status> statusList = new ArrayList<>();
            statusList.add(new ErrorStatus("error occurred", null));
            statusList.add(new InfoStatus("info message", null));
            Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

            // Use a threshold that filters out INFO but keeps WARN/ERROR.
            long threshold = Status.WARN; // WARN = 1, INFO = 0, ERROR = 2

            // ------------------------------------------------------------
            // Invoke the method under test
            // ------------------------------------------------------------
            StatusPrinter.print(sm, threshold);

            // ------------------------------------------------------------
            // Verify output
            // ------------------------------------------------------------
            String output = baos.toString();

            // The error message must be present
            assertThat(output, Matchers.containsString("error occurred"));
            // The info message must NOT be present because its level is below the threshold
            assertThat(output, Matchers.not(Matchers.containsString("info message")));
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
