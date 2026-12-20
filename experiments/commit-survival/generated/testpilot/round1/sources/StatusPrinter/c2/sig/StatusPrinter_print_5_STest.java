package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_5_STest {

    @Test
    public void testPrint() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // Build a real Context and add a status with an exception
            Context context = new ContextBase();
            RuntimeException ex = new RuntimeException("boom");
            context.getStatusManager().add(new ErrorStatus("Test error", this, ex));

            // Invoke the method under test
            StatusPrinter.print(context);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        String output = captured.toString();

        // Verify that the printed output contains the expected level, message and stack trace
        assertThat(output, containsString("ERROR"));
        assertThat(output, containsString("Test error"));
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
    }
}
