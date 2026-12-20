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

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_STest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Arrange – mock a Context with a StatusManager that contains a WARN status
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(mockStatus.getMessage()).thenReturn("test warning");
        Mockito.when(mockStatus.getOrigin()).thenReturn(this.getClass().getName());

        List<Status> statusList = Collections.singletonList(mockStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.err (StatusPrinter writes to System.err)
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setErr(new PrintStream(baos));

        try {
            // Act – invoke the method under test
            StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);
        } finally {
            // Restore original System.err even if the test fails
            System.setErr(originalErr);
        }

        // Assert – the warning should have been printed
        String output = baos.toString();
        assertTrue("Output should contain the WARN level", output.contains("WARN"));
        assertTrue("Output should contain the warning message", output.contains("test warning"));
    }
}
