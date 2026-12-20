package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_9_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream captureOut = new PrintStream(baos, true, "UTF-8");
        System.setOut(captureOut);

        try {
            // Prepare a mock Context
            Context mockContext = Mockito.mock(Context.class);
            Mockito.when(mockContext.getName()).thenReturn("mockContext");

            // Create two Status objects, one with a throwable
            Status status1 = new ErrorStatus("first message", mockContext);
            RuntimeException ex = new RuntimeException("test exception");
            Status status2 = new ErrorStatus("second message", mockContext, ex);

            List<Status> statusList = Arrays.asList(status1, status2);

            // Invoke the method under test
            StatusPrinter.print(statusList);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Verify the printed output
        String output = baos.toString("UTF-8");
        assertThat(output, containsString("first message"));
        assertThat(output, containsString("second message"));
        assertThat(output, containsString("java.lang.RuntimeException: test exception"));
    }
}
