package ch.qos.logback.core.util;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the static {@code StatusPrinter.print(List<Status>)} method.
 * The method delegates to the singleton instance, which prints each
 * {@link Status} to {@code System.out} (for non‑error levels) or
 * {@code System.err} (for error level). The test captures both streams
 * and verifies that the expected messages appear.
 */
public class StatusPrinter_print_9_SBTest {

    @Test
    public void testPrint() {
        // Prepare a list with one INFO and one ERROR status.
        List<Status> statusList = Arrays.asList(
                new InfoStatus("info-message", null),
                new ErrorStatus("error-message", null)
        );

        // Capture System.out and System.err.
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));

        try {
            // Invoke the static method under test.
            StatusPrinter.print(statusList);
        } finally {
            // Restore original streams even if the test fails.
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        String outString = outContent.toString();
        String errString = errContent.toString();

        // Verify that the INFO status was printed to System.out.
        assertThat(outString, Matchers.containsString("info-message"));
        // Verify that the ERROR status was printed to System.err.
        assertThat(errString, Matchers.containsString("error-message"));
    }
}
