package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Mock Context and StatusManager
            Context mockContext = Mockito.mock(Context.class);
            StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

            // Create an ErrorStatus (the message we will look for)
            Status errorStatus = new ErrorStatus("test error message", this);
            List<Status> statusList = Collections.singletonList(errorStatus);
            Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

            // Invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);

            // Verify that the output contains the error level and our message
            String output = baos.toString();
            assertThat(output, containsString("ERROR"));
            assertThat(output, containsString("test error message"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
