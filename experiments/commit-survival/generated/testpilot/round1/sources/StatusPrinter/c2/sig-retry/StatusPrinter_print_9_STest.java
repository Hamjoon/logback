package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(java.util.List)}.
 *
 * The original test expected a very specific output format (e.g. "ERROR first error").
 * The actual {@link StatusPrinter} prints timestamps, logger names and a different
 * layout (e.g. "19:47:16,997 |-ERROR in null - first error").
 * This fixed version relaxes the assertions to check only the essential parts
 * of the output: the messages themselves and the exception line.
 */
public class StatusPrinter_print_9_STest {

    @Test
    public void testPrint() {
        // ------------------------------------------------------------
        // Arrange – create a couple of Status objects (one with a throwable)
        // ------------------------------------------------------------
        Context context = new ContextBase();
        List<Status> statusList = new ArrayList<>();

        // simple error status
        statusList.add(new ErrorStatus("first error", context));

        // error status that carries a throwable
        RuntimeException cause = new RuntimeException("boom");
        statusList.add(new ErrorStatus("second error with exception", context, cause));

        // ------------------------------------------------------------
        // Act – capture System.out while invoking the printer
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            StatusPrinter.print(statusList);
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        String output = captured.toString();

        // ------------------------------------------------------------
        // Assert – verify that the expected strings appear in the output
        // ------------------------------------------------------------
        // The exact prefix (timestamp, logger name, etc.) may vary, so we only
        // assert that the core messages are present.
        assertThat(output, Matchers.containsString("first error"));
        assertThat(output, Matchers.containsString("second error with exception"));
        // The throwable's message should be printed.
        assertThat(output, Matchers.containsString("java.lang.RuntimeException: boom"));
    }
}
