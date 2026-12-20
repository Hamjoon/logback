package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_print_6_SDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create two mock Status objects with different timestamps
        Status oldStatus = Mockito.mock(Status.class);
        Status newStatus = Mockito.mock(Status.class);

        Mockito.when(oldStatus.getTimestamp()).thenReturn(1_000L);
        Mockito.when(newStatus.getTimestamp()).thenReturn(2_000L);

        // toString() is what StatusPrinter prints; give them identifiable strings
        Mockito.when(oldStatus.toString()).thenReturn("OLD_STATUS");
        Mockito.when(newStatus.toString()).thenReturn("NEW_STATUS");

        // The StatusManager should return a copy of the status list
        List<Status> statusList = Arrays.asList(oldStatus, newStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // Print only statuses with timestamp >= 1500
            StatusPrinter.print(mockContext, 1_500L);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // The output should contain the new status but not the old one
        assertThat(output, containsString("NEW_STATUS"));
        assertThat(output, not(containsString("OLD_STATUS")));

        // Also verify that the StatusManager was queried exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).getCopyOfStatusList();
        // Verify that each status's timestamp was inspected
        Mockito.verify(oldStatus, Mockito.atLeastOnce()).getTimestamp();
        Mockito.verify(newStatus, Mockito.atLeastOnce()).getTimestamp();
    }
}
