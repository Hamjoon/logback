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
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // create two mock Status objects with different timestamps
        Status oldStatus = Mockito.mock(Status.class);
        Mockito.when(oldStatus.getTimestamp()).thenReturn(1_000L);
        Mockito.when(oldStatus.getMessage()).thenReturn("old-message");
        // toString() is used by StatusPrinter for printing; make it return the message
        Mockito.when(oldStatus.toString()).thenReturn("old-message");

        Status newStatus = Mockito.mock(Status.class);
        Mockito.when(newStatus.getTimestamp()).thenReturn(2_000L);
        Mockito.when(newStatus.getMessage()).thenReturn("new-message");
        Mockito.when(newStatus.toString()).thenReturn("new-message");

        // the manager returns both statuses
        List<Status> statusList = Arrays.asList(oldStatus, newStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // threshold set between the two timestamps
            long threshold = 1_500L;
            StatusPrinter.print(mockContext, threshold);
        } finally {
            // ----- cleanup ------------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // the new status (timestamp > threshold) must appear
        assertThat(output, containsString("new-message"));
        // the old status (timestamp <= threshold) must NOT appear
        assertThat(output, not(containsString("old-message")));
    }
}
