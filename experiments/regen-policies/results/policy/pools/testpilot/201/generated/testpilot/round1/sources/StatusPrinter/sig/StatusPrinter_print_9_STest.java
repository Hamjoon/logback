package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_9_STest {

    @Test
    public void testPrint() {
        // Save original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Create first mock Status (no throwable)
            Status status1 = Mockito.mock(Status.class);
            Mockito.when(status1.getLevelString()).thenReturn("WARN");
            Mockito.when(status1.getMessage()).thenReturn("test warning");
            Mockito.when(status1.getThrowable()).thenReturn(null);

            // Create second mock Status (with throwable)
            Status status2 = Mockito.mock(Status.class);
            Mockito.when(status2.getLevelString()).thenReturn("ERROR");
            Mockito.when(status2.getMessage()).thenReturn("test error");
            RuntimeException ex = new RuntimeException("boom");
            Mockito.when(status2.getThrowable()).thenReturn(ex);

            // Assemble list
            List<Status> statusList = new ArrayList<>();
            statusList.add(status1);
            statusList.add(status2);

            // Invoke the method under test
            StatusPrinter.print(statusList);

            // Verify output
            String output = baos.toString();

            assertThat(output, containsString("WARN test warning"));
            assertThat(output, containsString("ERROR test error"));
            // The stack trace should contain the exception type and message
            assertThat(output, containsString("java.lang.RuntimeException: boom"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
