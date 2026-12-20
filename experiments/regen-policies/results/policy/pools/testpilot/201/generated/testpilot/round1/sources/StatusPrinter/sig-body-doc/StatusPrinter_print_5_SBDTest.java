package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class StatusPrinter_print_5_SBDTest {

    @Test
    public void testPrint() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create a mock Status whose toString returns a known value
        Status mockStatus = mock(Status.class);
        when(mockStatus.toString()).thenReturn("TEST_STATUS_MESSAGE");
        when(mockManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(mockStatus));

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Act: invoke the method under test
            StatusPrinter.print(mockContext);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Assert: the printed output contains the status message
        String output = baos.toString();
        assertTrue("Output should contain the mocked status message", output.contains("TEST_STATUS_MESSAGE"));

        // Verify that the StatusManager was queried for its status list
        verify(mockManager, times(1)).getCopyOfStatusList();
    }
}
