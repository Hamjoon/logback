package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_SBDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Save original System.out
        PrintStream originalOut = System.out;

        // ---------- Scenario 1: context contains an error status ----------
        ByteArrayOutputStream outError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outError));

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create a mock error Status
        Status mockErrorStatus = Mockito.mock(Status.class);
        Mockito.when(mockErrorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(mockErrorStatus.getMessage()).thenReturn("mock error message");

        // Status list containing the error
        List<Status> errorList = new ArrayList<>();
        errorList.add(mockErrorStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(errorList);

        // Invoke the method under test
        StatusPrinter.printIfErrorsOccured(mockContext);

        // Verify that something was printed and it contains the error message
        String printedError = outError.toString();
        assertTrue("Expected output to contain the error message", printedError.contains("mock error message"));

        // ---------- Scenario 2: context contains only non‑error statuses ----------
        ByteArrayOutputStream outNoError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outNoError));

        // Create a mock info Status (non‑error)
        Status mockInfoStatus = Mockito.mock(Status.class);
        Mockito.when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(mockInfoStatus.getMessage()).thenReturn("info message");

        // Status list containing only the info status
        List<Status> infoList = new ArrayList<>();
        infoList.add(mockInfoStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(infoList);

        // Invoke the method again
        StatusPrinter.printIfErrorsOccured(mockContext);

        // Verify that nothing was printed
        String printedInfo = outNoError.toString();
        assertTrue("Expected no output when there are no error statuses", printedInfo.isEmpty());

        // Restore original System.out
        System.setOut(originalOut);
    }
}
