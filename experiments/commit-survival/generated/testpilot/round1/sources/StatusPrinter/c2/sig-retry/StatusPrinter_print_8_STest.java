package ch.qos.logback.core.util;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link StatusPrinter#print(StatusManager)}.
 * <p>
 * The original test used {@link StatusPrinter#print(StatusManager, long)} and
 * treated the second argument as a level threshold, which is incorrect – the
 * second argument is a timestamp, not a severity filter.  This fixed test
 * creates a real {@link BasicStatusManager}, sets its level to {@code WARN},
 * adds an {@code ERROR} and an {@code INFO} status and verifies that only the
 * error is printed.
 * </p>
 */
public class StatusPrinter_print_8_STest {

    @Test
    public void testPrintFiltersByLevel() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ------------------------------------------------------------
            // Prepare a real StatusManager with level WARN and two statuses:
            //   - an ErrorStatus (level = ERROR)
            //   - an InfoStatus  (level = INFO)
            // ------------------------------------------------------------
            BasicStatusManager sm = new BasicStatusManager();
            sm.setLevel(Status.WARN); // filter out INFO, keep WARN and above
            sm.add(new ErrorStatus("error occurred", null));
            sm.add(new InfoStatus("info message", null));

            // ------------------------------------------------------------
            // Invoke the method under test
            // ------------------------------------------------------------
            StatusPrinter.print(sm);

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
