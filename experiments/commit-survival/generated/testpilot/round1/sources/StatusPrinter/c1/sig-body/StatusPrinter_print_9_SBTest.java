package ch.qos.logback.core.util;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_print_9_SBTest {

    @Test
    public void testPrint() {
        // Prepare a list of Status objects with different messages and a throwable
        List<Status> statusList = new ArrayList<>();
        statusList.add(new ErrorStatus("first error message", null));
        statusList.add(new ErrorStatus("second error with exception", null,
                new RuntimeException("boom")));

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

        // Verify that each status message appears in the printed output
        assertThat(output, containsString("first error message"));
        assertThat(output, containsString("second error with exception"));
        // Verify that the throwable's message is also printed
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
    }
}
