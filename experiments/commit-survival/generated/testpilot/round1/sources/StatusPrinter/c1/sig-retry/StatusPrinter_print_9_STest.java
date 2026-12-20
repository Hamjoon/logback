package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(java.util.List)}.
 */
public class StatusPrinter_print_9_STest {

    @Test
    public void testPrint() {
        // Prepare a context (required by Status objects)
        Context context = new ContextBase();

        // Create a simple status without a throwable
        ErrorStatus status1 = new ErrorStatus("first error", context);

        // Create a status that carries a throwable
        RuntimeException ex = new RuntimeException("boom");
        ErrorStatus status2 = new ErrorStatus("second error with exception", context, ex);

        // Assemble the list
        List<Status> statusList = new ArrayList<>();
        statusList.add(status1);
        statusList.add(status2);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Invoke the method under test
            StatusPrinter.print(statusList);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Convert captured output to a string
        String output = baos.toString();

        // The printer prefixes each entry with a line‑feed (CoreConstants.LINE_SEPARATOR)
        // Verify that both status messages appear
        assertThat(output, Matchers.containsString(CoreConstants.LINE_SEPARATOR + "ERROR first error"));
        assertThat(output, Matchers.containsString(CoreConstants.LINE_SEPARATOR + "ERROR second error with exception"));

        // Verify that the throwable's first line is printed with a leading tab
        String[] throwableLines = ThrowableToStringArray.convert(ex);
        assertTrue("Throwable stack trace should be printed", throwableLines.length > 0);
        assertThat(output, Matchers.containsString("\t" + throwableLines[0]));
    }
}
