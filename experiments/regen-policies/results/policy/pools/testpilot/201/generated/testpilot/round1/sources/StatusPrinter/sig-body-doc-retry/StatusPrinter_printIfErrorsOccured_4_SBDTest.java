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
        // Save original System.out so we can restore it later
        PrintStream originalOut = System.out;

        // -----------------------------------------------------------------
        // Scenario 1: the context contains at least one error status
        // -----------------------------------------------------------------
        ByteArrayOutputStream outError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outError));

        // Mock Context and a StatusManager that reports an error level
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockErrorManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockErrorManager);
        // The manager must claim that the highest level present is ERROR
        Mockito.when(mockErrorManager.getLevel()).thenReturn(Status.ERROR);

        // Create a mock error Status
        Status mockErrorStatus = Mockito.mock(Status.class);
        Mockito.when(mockErrorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(mockErrorStatus.getMessage()).thenReturn("mock error message");

        // The manager returns a list that contains the error status
        List<Status> errorList = new ArrayList<>();
        errorList.add(mockErrorStatus);
        Mockito.when(mockErrorManager.getCopyOfStatusList()).thenReturn(errorList);

        // Call the method under test
        StatusPrinter.printIfErrorsOccured(mockContext);

        // Verify that something was printed and that it contains the error message
        String printedError = outError.toString();
        assertTrue("Expected output to contain the error message", printedError.contains("mock error message"));

        // -----------------------------------------------------------------
        // Scenario 2: the context contains only non‑error statuses
        // -----------------------------------------------------------------
        ByteArrayOutputStream outNoError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outNoError));

        // Mock a StatusManager that reports INFO as the highest level
        StatusManager mockInfoManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockInfoManager);
        Mockito.when(mockInfoManager.getLevel()).thenReturn(Status.INFO);

        // Create a mock INFO status
        Status mockInfoStatus = Mockito.mock(Status.class);
        Mockito.when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(mockInfoStatus.getMessage()).thenReturn("info message");

        // The manager returns a list that contains only the INFO status
        List<Status> infoList = new ArrayList<>();
        infoList.add(mockInfoStatus);
        Mockito.when(mockInfoManager.getCopyOfStatusList()).thenReturn(infoList);

        // Call the method again
        StatusPrinter.printIfErrorsOccured(mockContext);

        // Verify that nothing was printed for the non‑error case
        String printedInfo = outNoError.toString();
        assertTrue("Expected no output when there are no error statuses", printedInfo.isEmpty());

        // Restore the original System.out
        System.setOut(originalOut);
    }
}
