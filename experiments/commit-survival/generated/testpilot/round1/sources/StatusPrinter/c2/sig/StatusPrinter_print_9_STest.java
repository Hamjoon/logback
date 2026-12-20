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
        assertThat(output, Matchers.containsString("ERROR first error"));
        assertThat(output, Matchers.containsString("ERROR second error with exception"));
        // the throwable's first line should be printed with a leading tab
        assertThat(output, Matchers.containsString("\tjava.lang.RuntimeException: boom"));
    }
}
