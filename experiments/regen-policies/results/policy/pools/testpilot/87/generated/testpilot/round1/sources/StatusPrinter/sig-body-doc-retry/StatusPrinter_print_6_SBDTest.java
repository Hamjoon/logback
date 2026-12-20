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

public class StatusPrinter_print_6_SBDTest {

    @Test
    public void testPrint() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // timestamps
        long threshold = System.currentTimeMillis();
        long oldTimestamp = threshold - 10_000L; // 10 seconds before
        long newTimestamp = threshold + 10_000L; // 10 seconds after

        // create two mock Status objects: one older than the threshold, one newer
        Status oldStatus = Mockito.mock(Status.class);
        Mockito.when(oldStatus.getMessage()).thenReturn("old-message");
        Mockito.when(oldStatus.getDate()).thenReturn(oldTimestamp);
        // level is not relevant for this test – return null
        Mockito.when(oldStatus.getLevel()).thenReturn(null);

        Status newStatus = Mockito.mock(Status.class);
        Mockito.when(newStatus.getMessage()).thenReturn("new-message");
        Mockito.when(newStatus.getDate()).thenReturn(newTimestamp);
        Mockito.when(newStatus.getLevel()).thenReturn(null);

        List<Status> statusList = Arrays.asList(oldStatus, newStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(mockContext, threshold);
        } finally {
            // ----- cleanup -----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString("UTF-8");
        // the newer status must appear
        assertThat(output, containsString("new-message"));
        // the older status must NOT appear
        assertThat(output, not(containsString("old-message")));
    }
}
