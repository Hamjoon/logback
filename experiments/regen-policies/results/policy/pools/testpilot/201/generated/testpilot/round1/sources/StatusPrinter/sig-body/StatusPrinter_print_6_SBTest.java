package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_print_6_SBTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Create three status objects with different levels
        Status info = new InfoStatus("info-message", null);
        Status warn = new WarnStatus("warn-message", null);
        Status error = new ErrorStatus("error-message", null);
        List<Status> statusList = Arrays.asList(info, warn, error);

        // Mock StatusManager to return the above list
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Mock Context to return the mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // Use a threshold that should filter out INFO (20000) but keep WARN (30000) and ERROR (40000)
            long warnThreshold = Status.WARN; // 30000L
            StatusPrinter.print(mockContext, warnThreshold);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // The output should contain WARN and ERROR messages
        assertTrue("Output should contain WARN message", output.contains("warn-message"));
        assertTrue("Output should contain ERROR message", output.contains("error-message"));

        // The output should NOT contain INFO message because it is below the threshold
        assertFalse("Output should NOT contain INFO message", output.contains("info-message"));
    }
}
