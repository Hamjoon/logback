package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusPrinter#print(StatusManager, long)}.
 */
public class StatusPrinter_print_8_SBTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Create two Status objects: one recent, one older than the threshold.
        long now = System.currentTimeMillis();
        long recentTime = now;
        long oldTime = now - 10_000L; // 10 seconds older

        // Use Mockito to create Status instances with the desired properties.
        Status recentStatus = Mockito.mock(Status.class);
        Mockito.when(recentStatus.getMessage()).thenReturn("recent-message");
        Mockito.when(recentStatus.getDate()).thenReturn(recentTime);
        Mockito.when(recentStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(recentStatus.getThrowable()).thenReturn(null);

        Status oldStatus = Mockito.mock(Status.class);
        Mockito.when(oldStatus.getMessage()).thenReturn("old-message");
        Mockito.when(oldStatus.getDate()).thenReturn(oldTime);
        Mockito.when(oldStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(oldStatus.getThrowable()).thenReturn(null);

        // Mock the StatusManager to return the list containing both statuses.
        List<Status> statusList = new ArrayList<>();
        statusList.add(recentStatus);
        statusList.add(oldStatus);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // Threshold of 5 seconds: only the recent status should survive.
            long threshold = 5_000L;
            StatusPrinter.print(sm, threshold);

            // ----- assert ------------------------------------------------------
            String output = baos.toString(CoreConstants.LINE_SEPARATOR);
            // The recent message must be present.
            assertThat(output, Matchers.containsString("recent-message"));
            // The old message must NOT be present.
            assertThat(output, Matchers.not(Matchers.containsString("old-message")));
            // The output should contain the level string "ERROR".
            assertThat(output, Matchers.containsString("ERROR"));
        } finally {
            // Restore original System.out even if the test fails.
            System.setOut(originalOut);
        }
    }
}
