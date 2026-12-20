package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Arrange – create a mock Context and a mock StatusManager that returns a single error status
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The error status we want to be printed. Its timestamp will be > 0, so any non‑negative threshold works.
        Status errorStatus = new ErrorStatus("Test error message", null);
        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Act – invoke the method under test with a threshold of 0 (so the error will be printed)
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – the printed output should contain the error message
        String output = capturedOut.toString();
        assertTrue("Output should contain the error message", output.contains("Test error message"));
        // Also verify that the output contains the word "ERROR" which is part of Logback's default formatting
        assertTrue("Output should indicate an error level", output.contains("ERROR"));
    }
}
