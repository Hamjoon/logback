package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_print_6_SBDTest {

    @Test
    public void testPrint() {
        // Arrange – create a mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create two Status objects, one below the threshold and one above it
        long threshold = 1_000L;

        InfoStatus below = new InfoStatus("below-threshold", this);
        below.setTimestamp(500L);   // older than threshold

        InfoStatus above = new InfoStatus("above-threshold", this);
        above.setTimestamp(1_500L); // newer than threshold

        List<Status> statusList = new ArrayList<>();
        statusList.add(below);
        statusList.add(above);

        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Act – invoke the method under test
            StatusPrinter.print(mockContext, threshold);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – output should contain only the message of the status above the threshold
        String output = baos.toString();

        assertTrue("Output should contain the message of the status above the threshold",
                output.contains("above-threshold"));
        assertFalse("Output should NOT contain the message of the status below the threshold",
                output.contains("below-threshold"));
    }
}
