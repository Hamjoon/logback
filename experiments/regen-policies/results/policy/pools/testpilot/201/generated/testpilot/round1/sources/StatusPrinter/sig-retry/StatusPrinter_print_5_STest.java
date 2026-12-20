package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_print_5_STest {

    @Test
    public void testPrint() {
        // Capture original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // 1. Verify behaviour when context is null
            // Cast null to Context to avoid ambiguous overload resolution
            StatusPrinter.print((Context) null);
            String outputNullContext = capturedOut.toString();
            assertTrue("Output should contain indication of null context",
                    outputNullContext.contains("null context"));
            // reset capture for next part
            capturedOut.reset();

            // 2. Verify normal printing of statuses
            // Mock a Status object
            Status mockStatus = Mockito.mock(Status.class);
            Mockito.when(mockStatus.toString()).thenReturn("TEST_STATUS_MESSAGE");

            // Mock StatusManager to return a list containing the mock status
            StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
            List<Status> statusList = Collections.singletonList(mockStatus);
            Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

            // Mock Context to return the mocked StatusManager
            Context mockContext = Mockito.mock(Context.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

            // Invoke the method under test
            StatusPrinter.print(mockContext);

            // Verify that the printed output contains the status string
            String output = capturedOut.toString();
            assertTrue("Printed output should contain the mocked status message",
                    output.contains("TEST_STATUS_MESSAGE"));
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
