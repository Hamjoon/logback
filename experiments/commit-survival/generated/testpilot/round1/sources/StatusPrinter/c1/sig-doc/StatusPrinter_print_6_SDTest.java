package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusPrinter_print_6_SDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // create two status objects with distinct timestamps
        ErrorStatus oldStatus = new ErrorStatus("old message", this, null);
        oldStatus.setTimestamp(1_000L); // below threshold

        ErrorStatus newStatus = new ErrorStatus("new message", this, null);
        newStatus.setTimestamp(2_000L); // above threshold

        List<Status> statusList = Arrays.asList(oldStatus, newStatus);

        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            long threshold = 1_500L;
            StatusPrinter.print(mockContext, threshold);
        } finally {
            // ----- cleanup ------------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // expected formatted strings (StatusPrinter uses StatusUtil.buildStrFromStatus)
        String expectedOld = StatusUtil.buildStrFromStatus(oldStatus);
        String expectedNew = StatusUtil.buildStrFromStatus(newStatus);

        // the output must contain the new status but not the old one
        assertThat(output, containsString(expectedNew));
        assertThat(output, not(containsString(expectedOld)));
    }
}
